package org.example.orderservice.models.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderRequestDTO(
        @NotNull(message = "customerId không được để trống")
        Long customerId,

        @NotNull(message = "productId không được để trống")
        Long productId,

        @NotNull(message = "quantity không được để trống")
        @Min(value = 1, message = "quantity phải lớn hơn 0")
        Integer quantity
) {
}
