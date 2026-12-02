package com.example.service_a.event;

import com.example.service_a.generated.Message;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class MessageProcessedEventIntegrationTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private MessageProcessedEventListener listener;

    @Test
    void shouldHandleEventPublishedThroughSpring(){

        Message message = new Message();
        message.setContent("Hello Service B");

        eventPublisher.publishEvent(new MessageProcessedEvent(message));

        assertEquals(
                "Hello Service B",
                listener.getLastProcessedMessage()
        );
    }
}
