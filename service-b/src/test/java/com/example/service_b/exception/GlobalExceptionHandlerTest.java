package com.example.service_b.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.example.service_b.filter.CorrelationIdFilter;
import com.example.service_b.model.ApiError;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class GlobalExceptionHandlerTest {

    @Test
    void shouldReturnStructuredErrorForInvalidMessage() {

        CorrelationIdFilter correlationIdFilter = new CorrelationIdFilter();

        GlobalExceptionHandler handler = new GlobalExceptionHandler(correlationIdFilter);

        InvalidMessageException exception = new InvalidMessageException("Message content is required");

        ResponseEntity<ApiError> response = handler.handleInvalidMessageException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ApiError error = response.getBody();

        assertNotNull(error);

        assertEquals("INVALID_MESSAGE", error.getCode());

        assertEquals("Message content is required", error.getMessage());
    }
}
