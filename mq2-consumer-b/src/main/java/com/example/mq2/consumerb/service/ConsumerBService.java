package com.example.mq2.consumerb.service;

import com.example.mq2.consumerb.domain.User;
import com.example.mq2.consumerb.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerBService {

    private static final Logger logger = LoggerFactory.getLogger(ConsumerBService.class);

    private final UserRepository userRepository;

    public ConsumerBService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RabbitListener(queues = "${spring.rabbitmq.queue}")
    public void receivedMessage(User user) {
        User saved = userRepository.save(user);
        logger.info("[consumer B] persisted " + saved);
        logger.info("[consumer B] User recieved: " + user);
    }
}
