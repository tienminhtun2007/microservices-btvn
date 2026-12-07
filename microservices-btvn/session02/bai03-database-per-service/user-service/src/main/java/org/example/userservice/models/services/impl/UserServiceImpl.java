package org.example.userservice.models.services.impl;

import org.example.userservice.exceptions.ResourceNotFoundException;
import org.example.userservice.models.dto.requests.UserRequest;
import org.example.userservice.models.dto.responses.UserResponse;
import org.example.userservice.models.mappers.UserMapper;
import org.example.userservice.models.repositories.UserRepository;
import org.example.userservice.models.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    @Override
    public UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public UserResponse create(UserRequest request) {
        return userMapper.toResponse(userRepository.save(userMapper.toEntity(request)));
    }
}
