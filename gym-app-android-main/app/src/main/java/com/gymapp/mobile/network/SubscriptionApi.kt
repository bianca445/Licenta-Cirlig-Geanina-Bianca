package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.SubscriptionPurchaseResponse
import com.gymapp.mobile.data.dto.SubscriptionRequestDTO
import com.gymapp.mobile.data.dto.SubscriptionResponseDTO
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SubscriptionApi {
    @POST("subscriptions/purchase")
    suspend fun purchaseSubscription(@Body request: SubscriptionRequestDTO): SubscriptionPurchaseResponse

    @GET("subscriptions/my")
    suspend fun getCurrentSubscription(): SubscriptionResponseDTO
}