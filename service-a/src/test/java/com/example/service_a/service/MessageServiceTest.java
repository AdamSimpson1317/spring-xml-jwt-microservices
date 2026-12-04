package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.service_a.client.ServiceBClient;
import com.example.service_a.config.RetryConfig;
import com.example.service_a.event.MessageProcessedEvent;
import com.example.service_a.generated.Message;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.net.http.HttpClient;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;

class MessageServiceTest {

    @Test
    void shouldMakeCorrelationIdAvailableInMdcDuringServiceBCall() {

        XmlMarshallingService marshallingService = new XmlMarshallingService();

        XmlUnmarshallingService unmarshallingService = new XmlUnmarshallingService();

        RetryConfig retryConfig = new RetryConfig(3, 0, 0);

        RetryService retryService = new RetryService(retryConfig, ignored -> {}, delay -> delay);

        AtomicReference<String> correlationIdDuringCall = new AtomicReference<>();

        ServiceBClient serviceBClient =
                new ServiceBClient("http://localhost:8081", retryService, HttpClient.newHttpClient(), 5000) {
                    @Override
                    public String sendXml(String xml, String correlationId) {

                        correlationIdDuringCall.set(MDC.get("correlationId"));

                        return """
                            <message>
                                <content>Processed: Hello Service B</content>
                            </message>
                            """;
                    }
                };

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

        String correlationId = "test-correlation-123";

        try {
            correlationIdService.addToMdc(correlationId);

            messageService.sendMessage(message);

            assertEquals(correlationId, correlationIdDuringCall.get());

            assertEquals(correlationId, MDC.get("correlationId"));

        } finally {
            correlationIdService.clearFromMdc();
        }
    }

    @Test
    void shouldPublishEventWhenMessageIsProcessedSuccessfully() {

        XmlMarshallingService marshallingService = new XmlMarshallingService();

        XmlUnmarshallingService unmarshallingService = new XmlUnmarshallingService();

        RetryConfig retryConfig = new RetryConfig(3, 0, 0);

        RetryService retryService = new RetryService(retryConfig, ignored -> {}, delay -> delay);

        ServiceBClient serviceBClient =
                new ServiceBClient("http://localhost:8081", retryService, HttpClient.newHttpClient(), 5000) {
                    @Override
                    public String sendXml(String xml, String correlationId) {
                        return """
                        <message>
                            <content>Processed: Hello Service B</content>
                        </message>
                        """;
                    }
                };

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

        messageService.sendMessage(message);

        verify(eventPublisher).publishEvent(new MessageProcessedEvent(message));
    }
}
