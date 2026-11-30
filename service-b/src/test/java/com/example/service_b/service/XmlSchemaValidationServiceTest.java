package com.example.service_b.service;

import com.example.service_b.exception.XmlSchemaValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class XmlSchemaValidationServiceTest {

    @Test
    void shouldRejectXmlThatDoesNotMatchSchema() {

        String invalidXml = """
                <message>
                    <wrongElement>Hello Service B</wrongElement>
                </message>
                """;

        XmlSchemaValidationService validationService =
                new XmlSchemaValidationService();

        assertThrows(
                XmlSchemaValidationException.class,
                () -> validationService.validate(invalidXml)
        );
    }

    @Test
    void shouldAcceptXmlThatMatchesSchema() {

        String validXml = """
            <message>
                <content>Hello Service B</content>
            </message>
            """;

        XmlSchemaValidationService validationService =
                new XmlSchemaValidationService();

        assertDoesNotThrow(
                () -> validationService.validate(validXml)
        );
    }
}