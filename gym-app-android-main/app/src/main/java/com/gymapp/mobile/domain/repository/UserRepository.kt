package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.LoginResponse
import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.UpdateUserRequest
import com.gymapp.mobile.data.dto.UserLoginDTO
import com.gymapp.mobile.data.dto.UserRegistrationDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import java.util.UUID

interface UserRepository {
    suspend fun register(data: UserRegistrationDTO): MessageResponse
    suspend fun login(data: UserLoginDTO): LoginResponse
    suspend fun updateUser(userId: UUID, request: UpdateUserRequest): UserResponseDTO

    suspend fun getCurrentUser(): UserResponseDTO
}