package org.example.appointmentservice.models.dto.responses;

import org.example.appointmentservice.models.constants.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponseDTO(
        Long id,
        Long patientId,
        Long doctorId,
        LocalDateTime appointmentDate,
        String reason,
        AppointmentStatus status
) {
}
