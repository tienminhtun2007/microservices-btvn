package org.example.pharmacyservice.models.dto.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MedicineRequestDTO(
        @NotBlank(message = "Mã thuốc không được để trống")
        String code,

        @NotBlank(message = "Tên thuốc không được để trống")
        String name,

        @NotNull(message = "Giá thuốc không được để trống")
        @DecimalMin(value = "1", message = "Giá thuốc phải lớn hơn 0")
        BigDecimal price,

        @NotNull(message = "Tồn kho tại chỗ không được để trống")
        @Min(value = 0, message = "Tồn kho tại chỗ không được âm")
        Integer localStock
) {
}
