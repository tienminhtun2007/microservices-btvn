package org.example.pharmacyservice.models.dto.responses;

import java.math.BigDecimal;

public record MedicineResponseDTO(
        Long id,
        String code,
        String name,
        BigDecimal price,
        Integer localStock
) {
}
