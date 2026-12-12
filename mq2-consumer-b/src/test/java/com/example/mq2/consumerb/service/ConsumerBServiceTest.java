package com.example.mq2.consumerb.service;

import com.example.mq2.consumerb.domain.User;
import com.example.mq2.consumerb.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsumerBServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ConsumerBService consumerBService;

    @Test
    @DisplayName("le second consumer persiste lui aussi le message recu")
    void receivedMessagePersiste() {
        User recu = new User(null, "U-201", "Nadia CHERKAOUI");
        when(userRepository.save(any(User.class))).thenReturn(new User(11L, "U-201", "Nadia CHERKAOUI"));

        consumerBService.receivedMessage(recu);

        verify(userRepository).save(recu);
    }
}
