package org.example.pharmacyservice.models.dto.responses;

public record StockCheckResponseDTO(
        String medicineCode,
        Integer quantity,
        String source,
        String message
) {
}
