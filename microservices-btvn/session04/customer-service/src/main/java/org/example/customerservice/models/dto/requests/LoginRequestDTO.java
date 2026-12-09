package org.example.customerservice.models.dto.requests;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "Email must be not empty")
        String email,

        @NotBlank(message = "Password must be not empty")
        String password
) {
}
