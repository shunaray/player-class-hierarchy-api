package com.example.playerclasses.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Global exception handler for the application.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    public static final String CORRELATION_ID = "correlationId";

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiError> handleEntityNotFound(EntityNotFoundException ex) {
        String correlationId = generateCorrelationId();
        log.warn("[{}] Entity not found: {}", correlationId, ex.getMessage());

        Map<String, String> details = new HashMap<>();
        details.put(CORRELATION_ID, correlationId);

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("NOT_FOUND", "The requested resource was not found", details));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String correlationId = generateCorrelationId();
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        errors.put(CORRELATION_ID, correlationId);

        log.warn("[{}] Validation failed: {}", correlationId, errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("VALIDATION_FAILED", "Input validation failed", errors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex) {
        String correlationId = generateCorrelationId();
        log.warn("[{}] Constraint violation: {}", correlationId, ex.getMessage());

        Map<String, String> details = new HashMap<>();
        details.put(CORRELATION_ID, correlationId);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("CONSTRAINT_VIOLATION", "Data constraint violation", details));
    }

    @ExceptionHandler(CircularReferenceException.class)
    public ResponseEntity<ApiError> handleCircularReference(CircularReferenceException ex) {
        String correlationId = generateCorrelationId();
        log.warn("[{}] Circular reference detected: {}", correlationId, ex.getMessage());

        Map<String, String> details = new HashMap<>();
        details.put(CORRELATION_ID, correlationId);
        details.put("detail", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("CIRCULAR_REFERENCE",
                        "Circular reference detected in parent-child relationship",
                        details));
    }

    @ExceptionHandler(InvalidParentException.class)
    public ResponseEntity<ApiError> handleInvalidParent(InvalidParentException ex) {
        String correlationId = generateCorrelationId();
        log.warn("[{}] Invalid parent relationship: {}", correlationId, ex.getMessage());

        Map<String, String> details = new HashMap<>();
        details.put(CORRELATION_ID, correlationId);
        details.put("detail", ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("INVALID_PARENT",
                        "Invalid parent reference",
                        details));
    }

    @ExceptionHandler(DataInitializationException.class)
    public ResponseEntity<ApiError> handleDataInitialization(DataInitializationException ex) {
        String correlationId = generateCorrelationId();
        log.error("[{}] Data initialization failed", correlationId, ex);

        Map<String, String> details = new HashMap<>();
        details.put(CORRELATION_ID, correlationId);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("INITIALIZATION_FAILED",
                        "Failed to initialize application data",
                        details));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex) {
        String correlationId = generateCorrelationId();
        log.error("[{}] Unexpected error occurred: {}", correlationId, ex.getClass().getSimpleName(), ex);

        Map<String, String> details = new HashMap<>();
        details.put(CORRELATION_ID, correlationId);
        details.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("INTERNAL_ERROR",
                        "An unexpected error occurred. Please contact support with the correlation ID.",
                        details));
    }

    /**
     * Generates a unique correlation ID for tracking errors across logs.
     */
    private String generateCorrelationId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
