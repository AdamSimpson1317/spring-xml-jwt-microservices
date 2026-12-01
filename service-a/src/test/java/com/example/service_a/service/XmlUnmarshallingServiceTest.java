package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.service_a.exception.MalformedXmlException;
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

    @Test
    void shouldRejectXmlContainingDoctype() {

        XmlUnmarshallingService service = new XmlUnmarshallingService();

        String xmlWithDoctype = """
            <?xml version="1.0"?>
            <!DOCTYPE message [
                <!ENTITY external SYSTEM "file:///etc/passwd">
            ]>
            <message>
                <content>&external;</content>
            </message>
            """;

        assertThrows(MalformedXmlException.class, () -> service.unmarshal(xmlWithDoctype));
    }
}
