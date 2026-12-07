package org.example.userservice.models.mappers;

import org.example.userservice.models.dto.requests.UserRequest;
import org.example.userservice.models.dto.responses.UserResponse;
import org.example.userservice.models.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    User toEntity(UserRequest req);

    UserResponse toResponse(User user);

}
