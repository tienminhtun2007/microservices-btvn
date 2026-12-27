package org.example.medicineservice.models.dto.events;

public record PharmacyAlert(
        String type,
        String message
) {
}
