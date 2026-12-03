package com.example.service_b.messaging.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.service_b.generated.Message;
import com.example.service_b.message.xml.XmlMessageConsumer;
import com.example.service_b.service.XmlUnmarshallingService;
import org.junit.jupiter.api.Test;

public class XmlMessageConsumerTest {

    @Test
    void shouldConsumeXmlPayloadAndCreateMessage() {

        XmlUnmarshallingService unmarshallingService = new XmlUnmarshallingService();
        XmlMessageConsumer consumer = new XmlMessageConsumer(unmarshallingService);

        String xml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        Message message = consumer.receive(xml);

        assertEquals("Hello Service B", message.getContent());
    }
}
