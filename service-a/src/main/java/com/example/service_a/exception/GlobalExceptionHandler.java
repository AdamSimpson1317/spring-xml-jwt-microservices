package com.example.service_a.exception;

import com.example.service_a.model.ApiError;
import com.example.service_a.service.CorrelationIdService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final CorrelationIdService correlationIdService;

    public GlobalExceptionHandler(CorrelationIdService correlationIdService) {
        this.correlationIdService = correlationIdService;
    }

    private ApiError createApiError(String code, String message) {

        return new ApiError(
                code,
                message,
                correlationIdService.getCurrentCorrelationId(),
                Instant.now().toString());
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

    @ExceptionHandler(MalformedXmlException.class)
    public ResponseEntity<ApiError> handleMalformedXmlException(MalformedXmlException exception) {

        ApiError error = createApiError("MALFORMED_XML", exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }

    @ExceptionHandler(RetryExhaustedException.class)
    public ResponseEntity<ApiError> handleRetryExhaustedException(RetryExhaustedException exception) {

        ApiError error = createApiError("RETRY_EXHAUSTED", exception.getMessage());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }

    @ExceptionHandler(ServiceBClientException.class)
    public ResponseEntity<ApiError> handleServiceBClientException(ServiceBClientException exception) {

        ApiError error = createApiError("SERVICE_B_COMMUNICATION_FAILED", exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .contentType(MediaType.APPLICATION_XML)
                .body(error);
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<ApiError> handleCallNotPermittedException(CallNotPermittedException exception) {

        ApiError error = createApiError("CIRCUIT_BREAKER_OPEN", "Service B is temporarily unavailable");

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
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
