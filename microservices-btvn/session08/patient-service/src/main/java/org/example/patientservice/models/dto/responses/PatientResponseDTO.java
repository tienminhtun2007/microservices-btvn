package org.example.patientservice.models.dto.responses;

public record PatientResponseDTO(
        Long id,
        String fullName,
        String address,
        String medicalHistory
) {
}
