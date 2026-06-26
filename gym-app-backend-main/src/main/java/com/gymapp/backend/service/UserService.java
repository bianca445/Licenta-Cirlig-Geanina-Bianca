package com.gymapp.backend.service;

import com.gymapp.backend.dto.LoginResponse;
import com.gymapp.backend.dto.UpdateUserRequest;
import com.gymapp.backend.dto.UserLoginDTO;
import com.gymapp.backend.dto.UserResponseDTO;
import com.gymapp.backend.service.model.UserModel;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserModel registerUser(UserModel userModel);
    List<UserResponseDTO> getAllUsers();
    LoginResponse loginUser(UserLoginDTO userLoginDTO);
    UserResponseDTO updateUser(UUID userId, UpdateUserRequest request);
    UserResponseDTO getCurrentUser();
    UserResponseDTO promoteToTrainer(UUID userId);
    List<UserResponseDTO> getAllUsersWithoutSubscription();
    List<UserResponseDTO> getTrainers();

}
