package com.example.mq2.producer.controller;

import com.example.mq2.producer.domain.User;
import com.example.mq2.producer.service.ProducerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProducerController.class)
class ProducerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProducerService producerService;

    @Test
    @DisplayName("POST /api/produce transmet l utilisateur au service")
    void produceTransmetLUtilisateur() throws Exception {
        mockMvc.perform(post("/api/produce")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"U-101\",\"userName\":\"Salma BENNANI\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("user sent: User(userId=U-101, userName=Salma BENNANI)"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(producerService).sendMessage(captor.capture());
        assertEquals("U-101", captor.getValue().getUserId());
        assertEquals("Salma BENNANI", captor.getValue().getUserName());
    }
}
