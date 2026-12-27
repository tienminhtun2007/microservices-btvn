package org.example.orderservice.models.dto.responses;

import org.example.orderservice.models.constants.OrderStatus;

public record OrderResponseDTO(
        Long orderId,
        OrderStatus status,
        String message,
        long processingTimeMs
) {
}
