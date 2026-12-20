package org.example.patientservice.models.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record PatientRequestDTO(
        @NotBlank(message = "Họ tên bệnh nhân không được để trống")
        String fullName,

        @Past(message = "Ngày sinh phải là ngày trong quá khứ")
        LocalDate dateOfBirth,

        String gender,

        String phoneNumber,

        @NotBlank(message = "Địa chỉ không được để trống")
        String address,

        String medicalHistory
) {
}
