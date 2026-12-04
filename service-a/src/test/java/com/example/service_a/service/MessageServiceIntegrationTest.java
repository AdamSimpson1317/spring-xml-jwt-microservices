package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.example.service_a.client.ServiceBClient;
import com.example.service_a.config.RetryConfig;
import com.example.service_a.generated.Message;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.net.http.HttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

public class MessageServiceIntegrationTest {

    @Test
    void shouldSendMessageToServiceBAndReturnProcessedMessage() {

        RetryConfig retryConfig = new RetryConfig(3, 0, 0);
        RetryService retryService = new RetryService(retryConfig, ignored -> {}, delay -> delay);

        XmlMarshallingService marshallingService = new XmlMarshallingService();

        XmlUnmarshallingService unmarshallingService = new XmlUnmarshallingService();

        ServiceBClient serviceBClient =
                new ServiceBClient("http://localhost:8081", retryService, HttpClient.newHttpClient(), 5000);

        CorrelationIdService correlationIdService = new CorrelationIdService();
        ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

        MessageService messageService = new MessageService(
                marshallingService,
                unmarshallingService,
                serviceBClient,
                correlationIdService,
                eventPublisher,
                meterRegistry);

        Message message = new Message();
        message.setContent("Hello Service B");

        Message response = messageService.sendMessage(message);

        assertEquals("Processed: Hello Service B", response.getContent());
    }
}
