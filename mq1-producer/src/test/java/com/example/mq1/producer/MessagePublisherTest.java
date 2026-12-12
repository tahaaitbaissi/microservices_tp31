package com.example.mq1.producer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MessagePublisher.class)
class MessagePublisherTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RabbitTemplate template;

    @Test
    @DisplayName("POST /publish envoie le message dans l exchange topic")
    void publishEnvoieLeMessage() throws Exception {
        mockMvc.perform(post("/publish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Bonjour TP31\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("Message Published"));

        ArgumentCaptor<CustomMessage> captor = ArgumentCaptor.forClass(CustomMessage.class);
        verify(template).convertAndSend(
                eq(MQConfig.EXCHANGE), eq(MQConfig.ROUTING_KEY), captor.capture());

        CustomMessage envoye = captor.getValue();
        assertEquals("Bonjour TP31", envoye.getContent());
        assertNotNull(envoye.getMessageId());
        assertNotNull(envoye.getMessageDate());
    }
}
