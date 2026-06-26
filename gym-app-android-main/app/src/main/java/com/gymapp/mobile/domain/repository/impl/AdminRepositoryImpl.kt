package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.AdminSubscriptionDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import com.gymapp.mobile.domain.repository.AdminRepository
import com.gymapp.mobile.network.AdminApi
import java.util.UUID

class AdminRepositoryImpl (private val api: AdminApi) : AdminRepository {
    override suspend fun getAllSubscriptions(status: String?): List<AdminSubscriptionDTO> {
        return api.getAllSubscriptions(status)
    }
    override suspend fun deleteSubscription(id: UUID) {
        api.deleteSubscription(id)
    }

    override suspend fun approveCashPayment(id: UUID) {
        api.approveCashPayment(id)
    }

    override suspend fun getAllUsers(): List<UserResponseDTO> {
        return api.getAllUsers()
    }

    override suspend fun promoteToTrainer(id: UUID): UserResponseDTO {
        return api.promoteToTrainer(id)
    }

    override suspend fun getUsersWithoutSubscription(): List<UserResponseDTO> {
        return api.getUsersWithoutSubscription()
    }

    override suspend fun getTrainers(): List<UserResponseDTO> {
        return api.getTrainers()
    }
}