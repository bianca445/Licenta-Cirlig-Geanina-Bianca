package com.gymapp.mobile.data.dto

import java.util.UUID

data class AdminSubscriptionDTO(
    val id: UUID,
    val userId: UUID,
    val userName: String,
    val userEmail: String,
    val startDate: String?,
    val endDate: String?,
    val status: String,
    val type: String,
    val paymentMethod: String?
)
