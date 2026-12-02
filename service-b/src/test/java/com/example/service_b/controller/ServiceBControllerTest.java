package com.example.service_b.controller;

import static org.mockito.Mockito.*;

import com.example.service_b.event.MessageProcessedEvent;
import com.example.service_b.generated.Message;
import com.example.service_b.service.XmlMarshallingService;
import com.example.service_b.service.XmlSchemaValidationService;
import com.example.service_b.service.XmlUnmarshallingService;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

public class ServiceBControllerTest {

    @Test
    void shouldPublishEventWhenMessageIsProcessedSuccessfully() {

        XmlMarshallingService marshallingService = mock(XmlMarshallingService.class);

        XmlUnmarshallingService unmarshallingService = mock(XmlUnmarshallingService.class);

        XmlSchemaValidationService validationService = mock(XmlSchemaValidationService.class);

        ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

        ServiceBController controller =
                new ServiceBController(unmarshallingService, marshallingService, validationService, eventPublisher);

        String xml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        Message message = new Message();
        message.setContent("Hello Service B");

        when(unmarshallingService.unmarshal(xml)).thenReturn(message);

        when(marshallingService.marshal(message)).thenReturn("""
                    <message>
                        <content>Processed: Hello Service B</content>
                    </message>
                    """);

        controller.receiveXml(xml, "test-correlation-123");

        verify(eventPublisher).publishEvent(new MessageProcessedEvent(message));
    }
}
