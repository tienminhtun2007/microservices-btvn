package org.example.identityservice.models.dto.responses;

import org.example.identityservice.models.constants.Role;

import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String username,
        Role role
) {
}
