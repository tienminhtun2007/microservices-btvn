package org.example.pharmacyservice.models.dto.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BillItemDTO(
        @NotBlank(message = "Tên thuốc không được để trống")
        String medicineName,

        @NotNull(message = "Đơn giá không được để trống")
        @DecimalMin(value = "1", message = "Đơn giá phải lớn hơn 0")
        BigDecimal price,

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải lớn hơn 0")
        Integer quantity
) {
}
