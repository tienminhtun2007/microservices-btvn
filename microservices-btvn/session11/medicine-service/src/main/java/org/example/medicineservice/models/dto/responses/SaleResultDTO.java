package org.example.medicineservice.models.dto.responses;

public record SaleResultDTO(
        String staff,
        boolean success,
        String message,
        Integer remainingStock
) {
}
