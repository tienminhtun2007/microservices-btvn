package org.example.productservice.models.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductRequestDTO(
        @NotBlank(message = "Name must be not empty")
        String name,

        @NotBlank(message = "SKU must be not empty")
        String sku,

        @NotNull(message = "Import price must be not empty")
        @Min(value = 0, message = "Import price must not be negative")
        Double importPrice,

        @NotNull(message = "Sell price must be not empty")
        @Min(value = 1, message = "Sell price must be greater than 0")
        Double sellPrice,

        @NotNull(message = "Stock quantity must be not empty")
        @Min(value = 0, message = "Stock quantity must not be negative")
        Integer stockQuantity
) {
}
