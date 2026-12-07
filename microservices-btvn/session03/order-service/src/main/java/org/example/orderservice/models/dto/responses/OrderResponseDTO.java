package org.example.orderservice.models.dto.responses;

import org.example.orderservice.models.constants.OrderStatus;

import java.time.LocalDateTime;

public record OrderResponseDTO(
        Long id,
        Long customerId,
        Long productId,
        String productName,
        Double unitPrice,
        Integer quantity,
        Double totalAmount,
        LocalDateTime orderDate,
        OrderStatus status
) {
}
