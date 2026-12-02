package com.example.service_b.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.service_b.generated.Message;
import org.junit.jupiter.api.Test;

public class MessageProcessedEventListenerTest {

    @Test
    void shouldHandleProcessedMessageEvent() {

        MessageProcessedEventListener listener = new MessageProcessedEventListener();

        Message message = new Message();
        message.setContent("Processed: Hello Service B");

        MessageProcessedEvent event = new MessageProcessedEvent(message);
        listener.handleMessageProcessed(event);

        assertEquals("Processed: Hello Service B", listener.getLastProcessedMessage());
    }
}
