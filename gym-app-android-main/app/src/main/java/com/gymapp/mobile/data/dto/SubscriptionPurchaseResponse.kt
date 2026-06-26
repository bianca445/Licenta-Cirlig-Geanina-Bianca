package com.gymapp.mobile.data.dto

data class SubscriptionPurchaseResponse(
    val status: String,
    val clientSecret: String?,
    val message: String
)
