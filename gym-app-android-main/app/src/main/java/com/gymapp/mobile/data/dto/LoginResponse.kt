package com.gymapp.mobile.data.dto

import com.google.gson.annotations.SerializedName


data class LoginResponse(
    val user: UserResponseDTO,
    val token: String,
    val isActive: String
)
