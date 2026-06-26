package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.UserRegistrationDTO;
import com.gymapp.backend.dto.UserResponseDTO;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.service.model.UserModel;

public interface UserMapper {
    UserModel toModel(User entity);
    User toEntity(UserModel model);
    UserModel toModel(UserRegistrationDTO registrationDTO);
    UserResponseDTO toResponseDTO(UserModel model);
}
