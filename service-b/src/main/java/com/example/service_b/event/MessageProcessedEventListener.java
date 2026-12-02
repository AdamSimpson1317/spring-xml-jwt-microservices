package com.example.service_b.event;

import lombok.Getter;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Getter
@Component
public class MessageProcessedEventListener {

    private String lastProcessedMessage;

    @EventListener
    public void handleMessageProcessed(MessageProcessedEvent event) {
        lastProcessedMessage = event.message().getContent();
    }
}
