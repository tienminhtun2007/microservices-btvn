package org.example.orderservice.models.dto.responses;

public record ProductResponseDTO(
        Long id,
        String name,
        Double price,
        Integer stockQuantity,
        String description
) {
}
