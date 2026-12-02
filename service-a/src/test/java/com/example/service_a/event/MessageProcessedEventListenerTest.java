package com.example.service_a.event;

import com.example.service_a.generated.Message;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MessageProcessedEventListenerTest {

    @Test
    void shouldHandleProcessedMessageEvent() {

        MessageProcessedEventListener listener =
                new MessageProcessedEventListener();

        Message message = new Message();
        message.setContent("Hello Service B");

        MessageProcessedEvent event =
                new MessageProcessedEvent(message);

        listener.handleMessageProcessed(event);

        assertEquals(
                "Hello Service B",
                listener.getLastProcessedMessage());
    }
}
