package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.AdminSubscriptionDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.UUID

interface AdminApi {
    @GET("/api/admin/subscriptions")
    suspend fun getAllSubscriptions(@Query("status") status: String? = null): List<AdminSubscriptionDTO>

    @DELETE("/api/admin/subscriptions/{id}")
    suspend fun deleteSubscription(@Path("id") id: UUID): okhttp3.ResponseBody

    @POST("/api/admin/subscriptions/{id}/approve-cash")
    suspend fun approveCashPayment(@Path("id") id: UUID): okhttp3.ResponseBody

    @GET("/api/admin/users")
    suspend fun getAllUsers(): List<UserResponseDTO>

    @GET("/api/admin/users/no-subscription")
    suspend fun getUsersWithoutSubscription(): List<UserResponseDTO>

    @POST("/api/admin/users/{id}/promote-to-trainer")
    suspend fun promoteToTrainer(@Path("id") id: UUID): UserResponseDTO

    @GET("/api/admin/users/trainers")
    suspend fun getTrainers(): List<UserResponseDTO>

}