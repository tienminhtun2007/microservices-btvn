package org.example.identityservice.models.services.impl;

import org.example.identityservice.exceptions.DuplicateResourceException;
import org.example.identityservice.exceptions.ResourceNotFoundException;
import org.example.identityservice.models.constants.Role;
import org.example.identityservice.models.dto.requests.LoginRequestDTO;
import org.example.identityservice.models.dto.requests.RegisterRequestDTO;
import org.example.identityservice.models.dto.responses.TokenResponseDTO;
import org.example.identityservice.models.dto.responses.UserResponseDTO;
import org.example.identityservice.models.entities.User;
import org.example.identityservice.models.repositories.UserRepository;
import org.example.identityservice.models.services.AuthService;
import org.example.identityservice.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public UserResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username " + request.username() + " đã tồn tại");
        }
        User user = userRepository.save(User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role() == null ? Role.USER : request.role())
                .createdAt(LocalDateTime.now())
                .build());
        return new UserResponseDTO(user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    public TokenResponseDTO generateTestToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user " + username));
        return toTokenResponse(user);
    }

    @Override
    public TokenResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Bad credentials");
        }
        return toTokenResponse(user);
    }

    private TokenResponseDTO toTokenResponse(User user) {
        return new TokenResponseDTO(jwtUtil.generateToken(user), "Bearer", jwtUtil.getExpiration());
    }
}
