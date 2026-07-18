package com.careerconnect.ai.web.exception;

import com.careerconnect.ai.chat.exception.ChatServiceUnavailableException;
import com.careerconnect.ai.chat.exception.ChatTimeoutException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Centralized exception handler. Maps domain exceptions to standardized HTTP error responses.
 *
 * Standard error body:
 * {
 *   "timestamp": "2026-07-20T11:30:00",
 *   "status": 409,
 *   "code": "DUPLICATE_APPLICATION",
 *   "message": "...",
 *   "path": "/api/drives/DRV-101/applications"
 * }
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---- 404 Not Found ----

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request.getRequestURI());
    }

    // ---- 409 Conflict ----

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(
            DuplicateResourceException ex, HttpServletRequest request) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return error(HttpStatus.CONFLICT, ex.getCode(), ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidTransition(
            InvalidStatusTransitionException ex, HttpServletRequest request) {
        log.warn("Invalid status transition: {} → {}", ex.getFrom(), ex.getTo());
        return error(HttpStatus.CONFLICT, "INVALID_STATUS_TRANSITION", ex.getMessage(), request.getRequestURI());
    }

    // ---- 400 Bad Request ----

    @ExceptionHandler(IneligibleApplicationException.class)
    public ResponseEntity<Map<String, Object>> handleIneligible(
            IneligibleApplicationException ex, HttpServletRequest request) {
        log.warn("Ineligible application attempt: {}", ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, "INELIGIBLE_APPLICATION", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        String fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Validation failed: {}", fieldErrors);
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "Validation failed: " + fieldErrors, request.getRequestURI());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.getMessage(), request.getRequestURI());
    }

    // ---- 503 Service Unavailable ----

    @ExceptionHandler(ChatServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleChatUnavailable(
            ChatServiceUnavailableException ex, HttpServletRequest request) {
        log.warn("Chat service unavailable: {}", ex.getMessage());
        return error(HttpStatus.SERVICE_UNAVAILABLE, "CHAT_SERVICE_UNAVAILABLE",
                "The AI chat service is currently unavailable. All placement features remain operational.",
                request.getRequestURI());
    }

    @ExceptionHandler(ChatTimeoutException.class)
    public ResponseEntity<Map<String, Object>> handleChatTimeout(
            ChatTimeoutException ex, HttpServletRequest request) {
        log.warn("Chat service timeout: {}", ex.getMessage());
        return error(HttpStatus.SERVICE_UNAVAILABLE, "CHAT_SERVICE_TIMEOUT",
                "The AI chat service timed out. Please try again later.",
                request.getRequestURI());
    }

    // ---- 500 Internal Server Error (catch-all) ----

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "An unexpected error occurred. Please try again.", request.getRequestURI());
    }

    // ---- Helper ----

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status, String code, String message, String path) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("code", code);
        body.put("message", message);
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }
}
