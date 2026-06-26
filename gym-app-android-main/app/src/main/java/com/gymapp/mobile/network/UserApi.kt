package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.LoginResponse
import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.UpdateUserRequest
import com.gymapp.mobile.data.dto.UserLoginDTO
import com.gymapp.mobile.data.dto.UserRegistrationDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.UUID

interface UserApi {
    @POST("users/register")
    suspend fun registerUser(@Body registrationData: UserRegistrationDTO): MessageResponse

    @POST("users/login")
    suspend fun loginUser(@Body loginData: UserLoginDTO): LoginResponse

    @GET("users")
    suspend fun getAllUsers(): List<UserResponseDTO>

    @PUT("users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: UUID,
        @Body request: UpdateUserRequest
    ): UserResponseDTO

    @GET("users/me")
    suspend fun getCurrentUser(): UserResponseDTO
}