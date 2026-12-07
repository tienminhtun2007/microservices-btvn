package org.example.orderservice.models.dto.responses;

import org.example.orderservice.models.constants.OrderStatus;

import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        String customerName,
        Double totalAmount,
        OrderStatus status,
        LocalDateTime createdAt
) {
}
