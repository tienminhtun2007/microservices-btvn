package org.example.customerservice.models.dto.responses;

public record CustomerResponseDTO(
        Long id,
        String fullName,
        String email,
        String address
) {
}
