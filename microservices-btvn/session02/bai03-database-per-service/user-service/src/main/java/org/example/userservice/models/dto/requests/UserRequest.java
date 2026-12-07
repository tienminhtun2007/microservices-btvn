package org.example.userservice.models.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequest(
        @NotBlank(message = "Username must be not empty")
        String username,

        @NotBlank(message = "Full name must be not empty")
        String fullName,

        @NotBlank(message = "Email must be not empty")
        @Email(message = "Email is invalid")
        String email
) {
}
