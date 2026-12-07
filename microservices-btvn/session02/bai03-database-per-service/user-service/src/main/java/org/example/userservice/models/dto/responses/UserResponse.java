package org.example.userservice.models.dto.responses;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String email
) {
}
