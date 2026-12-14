package org.example.doctorservice.models.dto.responses;

public record DoctorResponseDTO(
        Long id,
        String name,
        String specialization
) {
}
