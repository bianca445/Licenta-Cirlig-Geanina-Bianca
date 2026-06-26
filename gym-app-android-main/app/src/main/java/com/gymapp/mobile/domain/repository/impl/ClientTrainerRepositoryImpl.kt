package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.clientTrainer.AddTrainerRequestDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientLastSessionSummaryDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientResponseDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientStatusDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerDecisionDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerResponseDTO
import com.gymapp.mobile.domain.repository.ClientTrainerRepository
import com.gymapp.mobile.network.ClientTrainerApi
import java.util.UUID

class ClientTrainerRepositoryImpl(
    private val api: ClientTrainerApi
) : ClientTrainerRepository {

    override suspend fun getAllTrainers(): List<TrainerResponseDTO> = api.getAllTrainers()

    override suspend fun sendRequest(request: AddTrainerRequestDTO): Boolean {
        return api.sendRequest(request).isSuccessful
    }

    override suspend fun getPendingRequests(): List<ClientResponseDTO> = api.getPendingRequests()

    override suspend fun handleDecision(decision: TrainerDecisionDTO): Boolean {
        return api.handleDecision(decision).isSuccessful
    }

    override suspend fun getCurrentTrainer(): TrainerResponseDTO? {
        return try {
            api.getCurrentTrainer()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getClientStatus(): ClientStatusDTO? {
        return try {
            api.getClientStatus()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getActiveClients(): List<ClientResponseDTO> = api.getActiveClients()

    override suspend fun getClientLastSession(clientId: UUID): ClientLastSessionSummaryDTO {
        return api.getClientLastSession(clientId)}
}