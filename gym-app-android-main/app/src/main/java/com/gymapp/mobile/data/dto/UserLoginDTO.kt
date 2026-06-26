package com.gymapp.mobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserLoginDTO (
    val email: String,
    val password: String
)