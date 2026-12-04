package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.example.service_a.client.ServiceBClient;
import com.example.service_a.generated.Message;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class MessageServiceMetricsTest {

    @Test
    void shouldRecordMessageProcessingDuration() {

        XmlMarshallingService marshallingService = mock(XmlMarshallingService.class);

        XmlUnmarshallingService unmarshallingService = mock(XmlUnmarshallingService.class);

        ServiceBClient serviceBClient = mock(ServiceBClient.class);

        CorrelationIdService correlationIdService = mock(CorrelationIdService.class);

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

        assertEquals(1, meterRegistry.timer("service.a.message.processing").count());
    }
}
