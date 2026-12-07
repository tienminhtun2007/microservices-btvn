package org.example.productservice.models.dto.responses;

public record ProductResponseDTO(
        Long id,
        String name,
        Double sellPrice
) {
}
