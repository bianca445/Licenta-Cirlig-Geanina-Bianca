package com.gymapp.mobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val timestamp: String,
    val status: Int,
    val message: String
)
