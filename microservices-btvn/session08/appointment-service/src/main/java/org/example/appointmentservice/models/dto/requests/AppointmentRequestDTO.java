package org.example.appointmentservice.models.dto.requests;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AppointmentRequestDTO(
        @NotNull(message = "patientId không được để trống")
        Long patientId,

        @NotNull(message = "doctorId không được để trống")
        Long doctorId,

        @NotNull(message = "Ngày giờ hẹn khám không được để trống")
        @Future(message = "Ngày giờ hẹn khám phải ở tương lai")
        LocalDateTime appointmentDate,

        @NotBlank(message = "Lý do khám không được để trống")
        String reason
) {
}
