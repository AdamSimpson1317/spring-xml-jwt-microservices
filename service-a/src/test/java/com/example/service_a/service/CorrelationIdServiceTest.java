package com.example.service_a.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class CorrelationIdServiceTest {

    @Test
    void shouldGenerateCorrelationId() {

        CorrelationIdService service = new CorrelationIdService();

        String correlationId = service.generate();

        assertNotNull(correlationId);
        assertFalse(correlationId.isBlank());
    }

    @Test
    void shouldAddGeneratedCorrelationIdToMdc() {

        CorrelationIdService service = new CorrelationIdService();

        String correlationId = service.generate();

        service.addToMdc(correlationId);

        assertEquals(correlationId, MDC.get("correlationId"));
    }
}
