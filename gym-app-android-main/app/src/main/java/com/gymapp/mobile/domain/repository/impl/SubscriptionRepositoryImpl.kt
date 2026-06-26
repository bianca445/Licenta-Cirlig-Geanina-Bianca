package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.SubscriptionPurchaseResponse
import com.gymapp.mobile.data.dto.SubscriptionRequestDTO
import com.gymapp.mobile.data.dto.SubscriptionResponseDTO
import com.gymapp.mobile.domain.repository.SubscriptionRepository
import com.gymapp.mobile.network.SubscriptionApi

class SubscriptionRepositoryImpl (private val api: SubscriptionApi) : SubscriptionRepository {
    override suspend fun getCurrentSubscription(): SubscriptionResponseDTO {
        return api.getCurrentSubscription()
    }

    override suspend fun purchaseSubscription(request: SubscriptionRequestDTO): SubscriptionPurchaseResponse {
        return api.purchaseSubscription(request)
    }
}