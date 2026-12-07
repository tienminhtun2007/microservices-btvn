package org.example.orderservice.models.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderRequest(
        @NotBlank(message = "Customer name must be not empty")
        String customerName,

        @NotNull(message = "Total amount must be not empty")
        @Min(value = 1, message = "Total amount must be greater than 0")
        Double totalAmount
) {
}
