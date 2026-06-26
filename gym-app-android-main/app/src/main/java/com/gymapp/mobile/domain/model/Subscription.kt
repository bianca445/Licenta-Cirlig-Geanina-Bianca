package com.gymapp.mobile.domain.model

data class Subscription(
    val startDate: String,
    val endDate: String?,
    val status: String,
    val type: String
)
