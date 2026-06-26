package com.gymapp.mobile.data.dto

import java.util.UUID


data class UserResponseDTO(
    val id: UUID,
    val firstName: String,
    val lastName : String,
    val email: String,
    val role: String,
    val createdAt: String
)
