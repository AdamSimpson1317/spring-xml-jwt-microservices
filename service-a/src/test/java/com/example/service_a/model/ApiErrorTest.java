package com.example.service_a.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;

public class ApiErrorTest {

    @Test
    void shouldMarshalApiErrorToXml() throws Exception {

        ApiError error = new ApiError(
                "XML_SCHEMA_VALIDATION_FAILED",
                "XML does not match message schema",
                "test-correlation-123",
                "2026-12-01T10:45:00Z");

        JAXBContext context = JAXBContext.newInstance(ApiError.class);

        Marshaller marshaller = context.createMarshaller();

        StringWriter writer = new StringWriter();

        marshaller.marshal(error, writer);

        String xml = writer.toString();

        assertTrue(xml.contains("<code>XML_SCHEMA_VALIDATION_FAILED</code>"));

        assertTrue(xml.contains("<message>XML does not match message schema</message>"));

        assertTrue(xml.contains("<correlationId>test-correlation-123</correlationId>"));
    }
}
