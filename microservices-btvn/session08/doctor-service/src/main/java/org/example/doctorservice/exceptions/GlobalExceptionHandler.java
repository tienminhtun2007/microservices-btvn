package org.example.doctorservice.exceptions;

import org.example.doctorservice.models.dto.wrappers.ApiResponseError;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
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

    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<ApiResponseError<?>> handleRequestNotPermitted(RequestNotPermitted ex) {
        log.warn("Rate limiter từ chối request: {}", ex.getMessage());
        return ResponseEntity.status(429).body(
                new ApiResponseError<>(LocalDateTime.now(), 429, "Too Many Requests", "Bạn đã gọi quá 5 lần trong 10 giây, vui lòng thử lại sau")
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
