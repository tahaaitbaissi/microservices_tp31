package com.example.mq1.consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MessageListenerTest {

    @Test
    @DisplayName("le listener consomme un CustomMessage sans erreur")
    void consommeUnMessage() {
        CustomMessage message = new CustomMessage("id-1", "Bonjour TP31", new Date());

        assertDoesNotThrow(() -> new MessageListener().listener(message));
    }
}
