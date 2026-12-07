package org.example.inventoryservice.models.dto.wrappers;

public record ApiResponse<T>(
        T data,
        int status,
        String message
) {
}
