package org.example.identityservice.controllers;

import org.example.identityservice.models.dto.requests.LoginRequestDTO;
import org.example.identityservice.models.dto.requests.RegisterRequestDTO;
import org.example.identityservice.models.dto.responses.TokenResponseDTO;
import org.example.identityservice.models.dto.responses.UserResponseDTO;
import org.example.identityservice.models.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    @GetMapping("/test-token")
    public ResponseEntity<TokenResponseDTO> testToken(@RequestParam String username) {
        return ResponseEntity.ok(authService.generateTestToken(username));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

}
