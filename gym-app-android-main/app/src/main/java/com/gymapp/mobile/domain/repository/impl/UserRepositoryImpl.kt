package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.UpdateUserRequest
import com.gymapp.mobile.data.dto.UserLoginDTO
import com.gymapp.mobile.data.dto.UserRegistrationDTO
import com.gymapp.mobile.domain.repository.UserRepository
import com.gymapp.mobile.network.UserApi
import java.util.UUID

class UserRepositoryImpl(private val api: UserApi) : UserRepository{
    override suspend fun register(data: UserRegistrationDTO) = api.registerUser(data)

    override suspend fun login(data: UserLoginDTO) = api.loginUser(data)

    override suspend fun updateUser(userId: UUID, request: UpdateUserRequest) =
        api.updateUser(userId, request)

    override suspend fun getCurrentUser() = api.getCurrentUser()
}
