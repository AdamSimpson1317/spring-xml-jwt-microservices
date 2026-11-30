package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.service_a.generated.Message;
import org.junit.jupiter.api.Test;

public class XmlUnmarshallingServiceTest {

    @Test
    void shouldUnmarshalXmlIntoMessage() {

        String xml = """
                <message>
                    <content>Processed: Hello Service B</content>
                </message>
                """;

        XmlUnmarshallingService service = new XmlUnmarshallingService();

        Message message = service.unmarshal(xml);

        assertEquals("Processed: Hello Service B", message.getContent());
    }
}
