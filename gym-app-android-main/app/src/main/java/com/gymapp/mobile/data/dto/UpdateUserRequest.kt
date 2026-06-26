package com.gymapp.mobile.data.dto

data class UpdateUserRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String? = null,
    val currentPassword: String,
    val newPassword: String? = null,
    val confirmNewPassword: String? = null
)
