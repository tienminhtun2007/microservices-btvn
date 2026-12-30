package org.example.identityservice.models.dto.responses;

public record TokenResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
