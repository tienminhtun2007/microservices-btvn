package org.example.inventoryservice.models.dto.responses;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        Integer quantity
) {
}
