package org.example.medicineservice.models.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ImportRequestDTO(
        @NotNull(message = "medicineId không được để trống")
        Long medicineId,

        @NotNull(message = "quantity không được để trống")
        @Min(value = 1, message = "quantity phải lớn hơn 0")
        Integer quantity
) {
}
