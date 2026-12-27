package org.example.promotionservice.models.dto.responses;

public record PromotionResponseDTO(
        String channel,
        Long productId,
        Long receivers,
        String message
) {
}
