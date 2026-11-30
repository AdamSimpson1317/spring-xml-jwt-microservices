package com.example.service_a.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.service_a.exception.XmlSchemaValidationException;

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
