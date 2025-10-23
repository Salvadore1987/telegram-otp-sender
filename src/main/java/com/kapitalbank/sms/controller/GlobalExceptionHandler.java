package com.kapitalbank.sms.controller;

import com.kapitalbank.sms.exception.SmsApiException;
import com.kapitalbank.sms.exception.SmsException;
import com.kapitalbank.sms.exception.SmsNetworkException;
import com.kapitalbank.sms.exception.SmsValidationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for REST API endpoints.
 *
 * Handles all exceptions thrown by controllers and services,
 * converting them to appropriate HTTP responses with error details.
 *
 * Provides consistent error response format across all endpoints.
 */
@Slf4j
@RestControllerAdvice
@ConditionalOnWebApplication
public class GlobalExceptionHandler {

    /**
     * Handles validation exceptions from @Valid annotations on request bodies.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors.toString(),
                request.getDescription(false)
        );

        log.warn("Validation error: {}", errors);

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles constraint violations from @Validated on method parameters.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex,
            WebRequest request) {

        String errors = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors,
                request.getDescription(false)
        );

        log.warn("Constraint violation: {}", errors);

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles custom SMS validation exceptions.
     */
    @ExceptionHandler(SmsValidationException.class)
    public ResponseEntity<ErrorResponse> handleSmsValidationException(
            SmsValidationException ex,
            WebRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "SMS validation failed",
                ex.getMessage(),
                request.getDescription(false)
        );

        log.warn("SMS validation error: {}", ex.getMessage());

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles API errors from Telegram Gateway.
     */
    @ExceptionHandler(SmsApiException.class)
    public ResponseEntity<ErrorResponse> handleSmsApiException(
            SmsApiException ex,
            WebRequest request) {

        // Map API status codes to appropriate HTTP status codes
        HttpStatus status = ex.getStatusCode() >= 500
                ? HttpStatus.BAD_GATEWAY
                : HttpStatus.BAD_REQUEST;

        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                "SMS API error",
                String.format("API returned status %d: %s", ex.getStatusCode(), ex.getMessage()),
                request.getDescription(false)
        );
        errorResponse.setApiStatusCode(ex.getStatusCode());
        errorResponse.setApiResponseBody(ex.getResponseBody());

        log.error("SMS API error: status={}, message={}", ex.getStatusCode(), ex.getMessage());

        return ResponseEntity.status(status).body(errorResponse);
    }

    /**
     * Handles network errors (timeouts, connection failures).
     */
    @ExceptionHandler(SmsNetworkException.class)
    public ResponseEntity<ErrorResponse> handleSmsNetworkException(
            SmsNetworkException ex,
            WebRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Network error",
                "Failed to communicate with SMS gateway: " + ex.getMessage(),
                request.getDescription(false)
        );

        log.error("Network error: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
    }

    /**
     * Handles generic SMS exceptions.
     */
    @ExceptionHandler(SmsException.class)
    public ResponseEntity<ErrorResponse> handleSmsException(
            SmsException ex,
            WebRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "SMS operation failed",
                ex.getMessage(),
                request.getDescription(false)
        );

        log.error("SMS error: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Handles all other unexpected exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex,
            WebRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal server error",
                "An unexpected error occurred: " + ex.getMessage(),
                request.getDescription(false)
        );

        log.error("Unexpected error: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Standard error response structure.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private LocalDateTime timestamp = LocalDateTime.now();
        private int status;
        private String error;
        private String message;
        private String path;
        private Integer apiStatusCode;
        private String apiResponseBody;

        public ErrorResponse(int status, String error, String message, String path) {
            this.status = status;
            this.error = error;
            this.message = message;
            this.path = path;
        }
    }
}
