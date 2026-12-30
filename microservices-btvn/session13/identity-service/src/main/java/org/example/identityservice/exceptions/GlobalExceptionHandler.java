package org.example.identityservice.exceptions;

import org.example.identityservice.models.dto.wrappers.ApiResponseError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseError<?>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(
                new ApiResponseError<>(LocalDateTime.now(), 400, "Bad Request", message)
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseError<?>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return ResponseEntity.status(404).body(
                new ApiResponseError<>(LocalDateTime.now(), 404, "Not Found", ex.getMessage())
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponseError<?>> handleBadCredentialsException(BadCredentialsException ex) {
        return ResponseEntity.status(401).body(
                new ApiResponseError<>(LocalDateTime.now(), 401, "Unauthorized", "Bad credentials")
        );
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponseError<?>> handleDuplicateResourceException(DuplicateResourceException ex) {
        return ResponseEntity.status(409).body(
                new ApiResponseError<>(LocalDateTime.now(), 409, "Conflict", ex.getMessage())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseError<?>> handleException(Exception ex) {
        log.error("Lỗi không xác định: {}", ex.getMessage());
        return ResponseEntity.status(500).body(
                new ApiResponseError<>(LocalDateTime.now(), 500, "Internal Server Error", ex.getMessage())
        );
    }

}
