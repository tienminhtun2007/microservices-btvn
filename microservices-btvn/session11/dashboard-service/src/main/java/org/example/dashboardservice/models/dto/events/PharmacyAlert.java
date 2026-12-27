package org.example.dashboardservice.models.dto.events;

public record PharmacyAlert(
        String type,
        String message
) {
}
