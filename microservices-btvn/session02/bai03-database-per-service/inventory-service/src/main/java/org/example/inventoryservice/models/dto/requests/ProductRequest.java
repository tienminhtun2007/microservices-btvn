package org.example.inventoryservice.models.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductRequest(
        @NotBlank(message = "Name must be not empty")
        String name,

        @NotBlank(message = "SKU must be not empty")
        String sku,

        @NotNull(message = "Quantity must be not empty")
        @Min(value = 0, message = "Quantity must not be negative")
        Integer quantity
) {
}
