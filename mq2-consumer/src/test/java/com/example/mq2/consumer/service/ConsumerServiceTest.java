package com.example.mq2.consumer.service;

import com.example.mq2.consumer.domain.User;
import com.example.mq2.consumer.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsumerServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ConsumerService consumerService;

    @Test
    @DisplayName("receivedMessage persiste l utilisateur recu")
    void receivedMessagePersiste() {
        User recu = new User(null, "U-101", "Salma BENNANI");
        User sauve = new User(7L, "U-101", "Salma BENNANI");
        when(userRepository.save(any(User.class))).thenReturn(sauve);

        consumerService.receivedMessage(recu);

        verify(userRepository).save(recu);
    }
}
