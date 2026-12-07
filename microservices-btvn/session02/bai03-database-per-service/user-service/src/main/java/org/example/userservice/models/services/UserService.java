package org.example.userservice.models.services;

import org.example.userservice.models.dto.requests.UserRequest;
import org.example.userservice.models.dto.responses.UserResponse;

import java.util.List;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse create(UserRequest request);

}
