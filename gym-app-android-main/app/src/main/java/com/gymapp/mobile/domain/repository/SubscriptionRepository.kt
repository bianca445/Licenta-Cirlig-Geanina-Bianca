package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.SubscriptionPurchaseResponse
import com.gymapp.mobile.data.dto.SubscriptionRequestDTO
import com.gymapp.mobile.data.dto.SubscriptionResponseDTO

interface SubscriptionRepository {
    suspend fun getCurrentSubscription(): SubscriptionResponseDTO
    suspend fun purchaseSubscription(request: SubscriptionRequestDTO): SubscriptionPurchaseResponse
}