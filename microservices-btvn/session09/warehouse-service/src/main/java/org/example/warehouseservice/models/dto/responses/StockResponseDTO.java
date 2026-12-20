package org.example.warehouseservice.models.dto.responses;

public record StockResponseDTO(
        String medicineCode,
        Integer quantity,
        String source
) {
}
