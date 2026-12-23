package org.example.pharmacyservice.models.dto.responses;

import org.example.pharmacyservice.models.events.OrderEvent;

public record CheckoutResponseDTO(
        String message,
        OrderEvent event,
        String topic,
        int partition,
        long offset
) {
}
