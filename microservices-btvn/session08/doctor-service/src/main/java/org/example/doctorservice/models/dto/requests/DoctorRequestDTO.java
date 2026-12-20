package org.example.doctorservice.models.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DoctorRequestDTO(
        @NotBlank(message = "Tên bác sĩ không được để trống")
        String name,

        @NotBlank(message = "Chuyên khoa không được để trống")
        String specialization,

        @Min(value = 0, message = "Số năm kinh nghiệm không được âm")
        Integer experienceYears,

        @Email(message = "Email không hợp lệ")
        String email,

        @NotNull(message = "Trạng thái không được để trống")
        Boolean status
) {
}
