package com.example.service_a.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.service_a.generated.Message;
import org.junit.jupiter.api.Test;

public class MessageProcessedEventListenerTest {

    @Test
    void shouldHandleProcessedMessageEvent() {

        MessageProcessedEventListener listener = new MessageProcessedEventListener();

        Message message = new Message();
        message.setContent("Hello Service B");

        MessageProcessedEvent event = new MessageProcessedEvent(message);

        listener.handleMessageProcessed(event);

        assertEquals("Hello Service B", listener.getLastProcessedMessage());
    }
}
