package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.clientTrainer.AddTrainerRequestDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientLastSessionSummaryDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientResponseDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientStatusDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerDecisionDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerResponseDTO
import java.util.UUID

interface ClientTrainerRepository {
    suspend fun getAllTrainers(): List<TrainerResponseDTO>
    suspend fun sendRequest(request: AddTrainerRequestDTO): Boolean
    suspend fun getPendingRequests(): List<ClientResponseDTO>
    suspend fun handleDecision(decision: TrainerDecisionDTO): Boolean
    suspend fun getCurrentTrainer(): TrainerResponseDTO?
    suspend fun getClientStatus(): ClientStatusDTO?
    suspend fun getActiveClients(): List<ClientResponseDTO>
    suspend fun getClientLastSession(clientId: UUID): ClientLastSessionSummaryDTO
}