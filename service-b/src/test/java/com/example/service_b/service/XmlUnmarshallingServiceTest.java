package com.example.service_b.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.service_b.exception.MalformedXmlException;
import com.example.service_b.generated.Message;
import org.junit.jupiter.api.Test;

class XmlUnmarshallingServiceTest {

    @Test
    void shouldUnmarshalXmlIntoMessage() {

        String xml = """
                <message>
                    <content>Hello Service B</content>
                </message>
                """;

        XmlUnmarshallingService service = new XmlUnmarshallingService();

        Message message = service.unmarshal(xml);

        assertEquals("Hello Service B", message.getContent());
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
