package org.example.orderservice.models.dto.wrappers;

public record ApiResponse<T>(
        T data,
        int status,
        String message
) {
}
