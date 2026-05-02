package com.courier.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

/**
 * Global exception handler — converts RuntimeExceptions into clean JSON responses.
 * NoResourceFoundException is intentionally NOT caught here so Spring MVC
 * can handle missing static resources / unknown URLs naturally (returns 404).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException ex) {
        if (ex instanceof NoResourceFoundException nrfe) {
            throw nrfe;
        }
        return ResponseEntity.status(400).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception ex) {
        if (ex instanceof NoResourceFoundException nrfe) {
            throw nrfe;
        }
        return ResponseEntity.status(500).body(Map.of("message", "Internal server error: " + ex.getMessage()));
    }
}
