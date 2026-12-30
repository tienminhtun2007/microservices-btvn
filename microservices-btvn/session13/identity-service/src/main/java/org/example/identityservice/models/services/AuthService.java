package org.example.identityservice.models.services;

import org.example.identityservice.models.dto.requests.LoginRequestDTO;
import org.example.identityservice.models.dto.requests.RegisterRequestDTO;
import org.example.identityservice.models.dto.responses.TokenResponseDTO;
import org.example.identityservice.models.dto.responses.UserResponseDTO;

public interface AuthService {

    UserResponseDTO register(RegisterRequestDTO request);

    TokenResponseDTO generateTestToken(String username);

    TokenResponseDTO login(LoginRequestDTO request);

}
