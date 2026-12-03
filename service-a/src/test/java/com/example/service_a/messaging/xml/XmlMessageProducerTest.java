package com.example.service_a.messaging.xml;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.service_a.generated.Message;
import com.example.service_a.service.XmlMarshallingService;
import org.junit.jupiter.api.Test;

public class XmlMessageProducerTest {

    @Test
    void shouldCreateXmlPayloadFromMessage() {

        XmlMarshallingService marshallingService = new XmlMarshallingService();
        XmlMessageProducer producer = new XmlMessageProducer(marshallingService);

        Message message = new Message();
        message.setContent("Hello Service B");

        String payload = producer.createPayload(message);

        assertTrue(payload.contains("<content>Hello Service B</content>"));
    }
}
