package org.example.orderservice.models.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderRequestDTO(
        @NotNull(message = "productId không được để trống")
        Long productId,

        @NotNull(message = "quantity không được để trống")
        @Min(value = 1, message = "quantity phải lớn hơn 0")
        Integer quantity,

        @NotBlank(message = "customerEmail không được để trống")
        @Email(message = "customerEmail không đúng định dạng")
        String customerEmail
) {
}
