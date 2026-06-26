package com.gymapp.mobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserRegistrationDTO(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)
