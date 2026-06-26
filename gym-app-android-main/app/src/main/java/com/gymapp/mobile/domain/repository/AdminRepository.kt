package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.AdminSubscriptionDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import java.util.UUID

interface AdminRepository {
    suspend fun getAllSubscriptions(status: String?): List<AdminSubscriptionDTO>
    suspend fun deleteSubscription(id: UUID)
    suspend fun approveCashPayment(id: UUID)
    suspend fun getAllUsers(): List<UserResponseDTO>
    suspend fun promoteToTrainer(id: UUID): UserResponseDTO
    suspend fun getUsersWithoutSubscription(): List<UserResponseDTO>
    suspend fun getTrainers(): List<UserResponseDTO>
}