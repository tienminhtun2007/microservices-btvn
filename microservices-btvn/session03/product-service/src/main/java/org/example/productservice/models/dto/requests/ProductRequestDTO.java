package org.example.productservice.models.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductRequestDTO(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        String name,

        @NotNull(message = "Giá sản phẩm không được để trống")
        @Min(value = 1, message = "Giá sản phẩm phải lớn hơn 0")
        Double price,

        @NotNull(message = "Số lượng tồn kho không được để trống")
        @Min(value = 0, message = "Số lượng tồn kho không được âm")
        Integer stockQuantity,

        String description
) {
}
