TP31 deux mini-projets Spring Boot avec RabbitMQ, le premier echange des messages JSON entre un producer REST et un consumer via un exchange topic, le second utilise un exchange fanout avec un producer et deux consumers qui persistent chacun les objets User dans MySQL.

Le projet Maven multi-modules regroupe les cinq applications :

```console
microservices-tp31/
  mq1-producer      (spring-rabbitmq-producer, port 8123)
  mq1-consumer      (spring-rabbitmq-consumer, port 8223)
  mq2-producer      (microservices-messaging-producer, port 8081)
  mq2-consumer      (microservices-messaging-consumer, port 8080, consumer A)
  mq2-consumer-b    (microservices-messaging-consumer-b, port 8082, consumer B)
```

Infrastructure utilisee, RabbitMQ tourne dans Docker avec le management et MySQL expose testdb :

```console
docker run -d --hostname rabbit --name rabbit-server -p 15672:15672 -p 5672:5672 rabbitmq:3.12.9-management
docker exec mysql mysql -uroot -p123 -e "CREATE DATABASE IF NOT EXISTS testdb;"
RabbitMQ : guest / guest sur localhost:5672, console http://localhost:15672
MySQL    : jdbc:mysql://localhost:3306/testdb, root / 123
```

Mini-projet 1, le producer declare un exchange topic, une queue et un binding, publie via RabbitTemplate avec le convertisseur Jackson, le consumer ecoute la queue et affiche le message :

```console
QUEUE       = tp31_message_queue
EXCHANGE    = tp31_message_exchange (topic)
ROUTING_KEY = tp31.routing
POST http://localhost:8123/publish   { "content": "..." }
```

Les messages JSON publies sont recus par le consumer sur la queue, visible dans la console RabbitMQ avec les deux queues tp31 :

![queues](imgs/img1.png)

Reponses du producer et messages affiches par le consumer du mini-projet 1 :

```console
POST /publish -> Message Published (200)
[TP31][MQ1] message recu : CustomMessage(messageId=..., content=Bonjour TP31 depuis Taha, ...)
[TP31][MQ1] message recu : CustomMessage(messageId=..., content=Deuxieme message JSON pour le consumer, ...)
```

Execution du mini-projet 1, publication et consommation :

![mq1](imgs/img2.png)

Pour le mini-projet 2 le choix s est porte sur un exchange fanout, il diffuse chaque message a toutes les queues liees sans tenir compte d une routing key, ce qui correspond exactement au besoin d un producer et de deux clients :

```console
EXCHANGE = tp31.user.fanout.exchange (fanout, durable)
QUEUE A  = tp31.user.queue.a  -> consumer A, port 8080, table users_tp31_a
QUEUE B  = tp31.user.queue.b  -> consumer B, port 8082, table users_tp31_b
POST http://localhost:8081/api/produce   { "userId": "U-101", "userName": "Salma BENNANI" }
```

La queue tp31.user.queue.a montre le binding vers l exchange fanout, la routing key est vide car un fanout l ignore, et un consumer est connecte :

![binding](imgs/img3.png)

Chaque POST du producer est diffuse une seule fois et les deux consumers le recoivent, chacun persiste sa propre copie dans sa table MySQL, les logs le confirment et les compteurs restent a zero cote RabbitMQ puisque tout est consomme :

```console
user sent: User(userId=U-101, userName=Salma BENNANI)
user sent: User(userId=U-102, userName=Yassine EL FASSI)
user sent: User(userId=U-103, userName=Omar TAZI)

[consumer A] persisted User(id=1, userId=U-101, userName=Salma BENNANI)
[consumer A] persisted User(id=2, userId=U-102, userName=Yassine EL FASSI)
[consumer A] persisted User(id=3, userId=U-103, userName=Omar TAZI)
[consumer B] persisted User(id=1, userId=U-101, userName=Salma BENNANI)
[consumer B] persisted User(id=2, userId=U-102, userName=Yassine EL FASSI)
[consumer B] persisted User(id=3, userId=U-103, userName=Omar TAZI)

users_tp31_a -> 3 lignes, users_tp31_b -> 3 lignes
```

Logs des deux consumers et contenu des deux tables MySQL :

![mysql](imgs/img4.png)

Tests JUnit 5 et Mockito, un test par module, les controllers producer sont testes avec MockMvc et RabbitTemplate ou ProducerService simule, les deux consumers MySQL avec un repository simule :

```console
Running com.example.mq1.producer.MessagePublisherTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
Running com.example.mq1.consumer.MessageListenerTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
Running com.example.mq2.producer.controller.ProducerControllerTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
Running com.example.mq2.consumer.service.ConsumerServiceTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
Running com.example.mq2.consumerb.service.ConsumerBServiceTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Resultats des tests :

![tests](imgs/img5.png)

Quelques choix d implementation. Les noms d exchange, de queue et de routing key ont ete prefixes tp31 pour distinguer le travail, le message JSON du mini-projet 1 utilise content au lieu de message, les tables MySQL s appellent users_tp31_a et users_tp31_b avec les colonnes user_ref et user_name. Le producer du mini-projet 2 publie dans le fanout sans routing key, les deux consumers declarent chacun leur queue durable liee au meme exchange, ce qui garantit une copie du message par client. Le consumer du mini-projet 1 n embarque pas de serveur web, le port 8223 n est donc pas un endpoint HTTP.
