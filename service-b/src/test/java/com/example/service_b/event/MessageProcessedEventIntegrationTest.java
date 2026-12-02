package com.example.service_b.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.service_b.generated.Message;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

@SpringBootTest
public class MessageProcessedEventIntegrationTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private MessageProcessedEventListener listener;

    @Test
    void shouldHandleEventPublishedThroughSpring() {

        Message message = new Message();
        message.setContent("Processed: Hello Service B");

        eventPublisher.publishEvent(new MessageProcessedEvent(message));

        assertEquals("Processed: Hello Service B", listener.getLastProcessedMessage());
    }
}
