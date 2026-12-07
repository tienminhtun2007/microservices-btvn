package org.example.orderservice.exceptions;

import org.example.orderservice.models.dto.wrappers.ApiResponseError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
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

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponseError<?>> handleBadRequestException(BadRequestException ex) {
        return ResponseEntity.badRequest().body(
                new ApiResponseError<>(LocalDateTime.now(), 400, "Bad Request", ex.getMessage())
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

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponseError<?>> handleDataAccessException(DataAccessException ex) {
        log.error("Lưu dữ liệu vào order_db thất bại: {}", ex.getMessage());
        return ResponseEntity.status(500).body(
                new ApiResponseError<>(LocalDateTime.now(), 500, "Internal Server Error", "Không thể lưu đơn hàng vào cơ sở dữ liệu, vui lòng thử lại sau")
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
