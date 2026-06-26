package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.UserRegistrationDTO;
import com.gymapp.backend.dto.UserResponseDTO;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.mapper.UserMapper;
import com.gymapp.backend.service.model.UserModel;
import org.springframework.stereotype.Component;

@Component
public class UserMapperImpl implements UserMapper {
    @Override
    public UserModel toModel(User entity) {
        if (entity == null) return null;

        return UserModel.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .role(entity.getRole())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    @Override
    public User toEntity(UserModel model) {
        if(model == null) return null;

        return User.builder()
                .id(model.getId())
                .firstName(model.getFirstName())
                .lastName(model.getLastName())
                .email(model.getEmail())
                .password(model.getPassword())
                .role(model.getRole())
                .build();
    }

    @Override
    public UserModel toModel(UserRegistrationDTO registrationDTO) {
        if (registrationDTO == null) return null;
        return UserModel.builder()
                .firstName(registrationDTO.getFirstName())
                .lastName(registrationDTO.getLastName())
                .email(registrationDTO.getEmail())
                .password(registrationDTO.getPassword())
                .build();
    }

    @Override
    public UserResponseDTO toResponseDTO(UserModel model) {
        if (model == null) return null;
        return UserResponseDTO.builder()
                .id(model.getId())
                .firstName(model.getFirstName())
                .lastName(model.getLastName())
                .email(model.getEmail())
                .role(model.getRole())
                .createdAt(model.getCreatedAt())
                .build();
    }
}
