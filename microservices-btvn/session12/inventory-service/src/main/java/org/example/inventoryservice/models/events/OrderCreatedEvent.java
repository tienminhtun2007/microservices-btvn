package org.example.inventoryservice.models.events;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record OrderCreatedEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        String customerEmail,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt
) {
}
