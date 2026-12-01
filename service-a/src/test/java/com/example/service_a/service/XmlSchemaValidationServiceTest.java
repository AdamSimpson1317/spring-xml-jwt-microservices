package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.service_a.exception.XmlSchemaValidationException;
import org.junit.jupiter.api.Test;

class XmlSchemaValidationServiceTest {

    @Test
    void shouldRejectXmlThatDoesNotMatchSchema() {

        String invalidXml = """
                <message>
                    <wrongElement>Hello Service B</wrongElement>
                </message>
                """;

        XmlSchemaValidationService validationService = new XmlSchemaValidationService();

        assertThrows(XmlSchemaValidationException.class, () -> validationService.validate(invalidXml));
    }

    @Test
    void shouldAcceptXmlThatMatchesSchema() {

        String validXml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        XmlSchemaValidationService validationService = new XmlSchemaValidationService();

        assertDoesNotThrow(() -> validationService.validate(validXml));
    }

    @Test
    void shouldRejectXmlContainingDoctype() {

        String xmlWithDoctype = """
            <?xml version="1.0"?>
            <!DOCTYPE message [
                <!ENTITY external SYSTEM "file:///etc/passwd">
            ]>
            <message>
                <content>&external;</content>
            </message>
            """;

        XmlSchemaValidationService validationService = new XmlSchemaValidationService();

        assertThrows(XmlSchemaValidationException.class, () -> validationService.validate(xmlWithDoctype));
    }
}
