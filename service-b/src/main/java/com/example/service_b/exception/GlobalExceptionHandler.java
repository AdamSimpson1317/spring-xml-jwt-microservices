package com.example.service_b.exception;

import com.example.service_b.filter.CorrelationIdFilter;
import com.example.service_b.model.ApiError;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final CorrelationIdFilter correlationIdFilter;

    private ApiError createApiError(String code, String message) {

        return new ApiError(
                code,
                message,
                correlationIdFilter.getCurrentCorrelationId(),
                Instant.now().toString());
    }

    public GlobalExceptionHandler(CorrelationIdFilter correlationIdFilter) {
        this.correlationIdFilter = correlationIdFilter;
    }

    @ExceptionHandler(MalformedXmlException.class)
    public ResponseEntity<ApiError> handleMalformedXmlException(MalformedXmlException exception) {

        ApiError error = createApiError("MALFORMED_XML", "Invalid XML");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }

    @ExceptionHandler(InvalidMessageException.class)
    public ResponseEntity<ApiError> handleInvalidMessageException(InvalidMessageException exception) {

        ApiError error = createApiError("INVALID_MESSAGE", exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }

    @ExceptionHandler(MessageMarshallingException.class)
    public ResponseEntity<ApiError> handleMessageMarshallingException(MessageMarshallingException exception) {

        ApiError error = createApiError("MESSAGE_MARSHALLING_FAILED", exception.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }

    @ExceptionHandler(XmlSchemaValidationException.class)
    public ResponseEntity<ApiError> handleXmlSchemaValidationException(XmlSchemaValidationException exception) {

        ApiError error = createApiError("XML_SCHEMA_VALIDATION_FAILED", exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }
}
