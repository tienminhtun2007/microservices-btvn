package org.example.promotionservice.models.dto.requests;

import jakarta.validation.constraints.NotNull;

public record PromotionRequestDTO(
        @NotNull(message = "productId không được để trống")
        Long productId,

        String campaign
) {
}
