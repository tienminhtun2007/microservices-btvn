package org.example.customerservice.models.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequestDTO(
        @NotBlank(message = "Full name must be not empty")
        String fullName,

        @NotBlank(message = "Email must be not empty")
        @Email(message = "Email is invalid")
        String email,

        @NotBlank(message = "Password must be not empty")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password,

        String address
) {
}
