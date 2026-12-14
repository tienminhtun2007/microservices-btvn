package org.example.appointmentservice.exceptions;

import org.example.appointmentservice.models.dto.wrappers.ApiResponseError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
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

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ApiResponseError<?>> handleServiceUnavailableException(ServiceUnavailableException ex) {
        return ResponseEntity.status(503).body(
                new ApiResponseError<>(LocalDateTime.now(), 503, "Service Unavailable", ex.getMessage())
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseError<?>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(
                new ApiResponseError<>(LocalDateTime.now(), 400, "Bad Request", "Dữ liệu gửi lên không đúng định dạng")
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
