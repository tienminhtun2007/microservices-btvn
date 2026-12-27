package org.example.productservice.models.dto.responses;

public record PurchaseResultDTO(
        String customer,
        boolean success,
        String message
) {
}
