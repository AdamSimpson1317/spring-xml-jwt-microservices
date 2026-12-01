package com.example.service_a.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.example.service_a.model.ApiError;
import com.example.service_a.service.CorrelationIdService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class GlobalExceptionHandlerTest {

    @Test
    void shouldReturn502ForServiceBClientException() {

        CorrelationIdService correlationIdService = new CorrelationIdService();

        GlobalExceptionHandler handler = new GlobalExceptionHandler(correlationIdService);

        ServiceBClientException exception = new ServiceBClientException("Service B returned HTTP 400");

        ResponseEntity<ApiError> response = handler.handleServiceBClientException(exception);

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
    }

    @Test
    void shouldReturn503ForRetryExhaustedException() {

        CorrelationIdService correlationIdService = new CorrelationIdService();

        GlobalExceptionHandler handler = new GlobalExceptionHandler(correlationIdService);

        RetryExhaustedException exception = new RetryExhaustedException(
                "Operation failed after maximum retry attempts", new RuntimeException("Service B unavailable"));

        ResponseEntity<ApiError> response = handler.handleRetryExhaustedException(exception);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());

        ApiError error = response.getBody();

        assertNotNull(error);

        assertEquals("Operation failed after maximum retry attempts", error.getMessage());

        assertEquals("RETRY_EXHAUSTED", error.getCode());
    }
}
