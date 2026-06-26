package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.clientTrainer.AddTrainerRequestDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientLastSessionSummaryDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientResponseDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientStatusDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerDecisionDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerResponseDTO
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.UUID

interface ClientTrainerApi {
    @GET("/api/client-trainer/trainers")
    suspend fun getAllTrainers(): List<TrainerResponseDTO>

    @POST("/api/client-trainer/client-request")
    suspend fun sendRequest(@Body request: AddTrainerRequestDTO): Response<ResponseBody>

    @GET("/api/client-trainer/status")
    suspend fun getClientStatus(): ClientStatusDTO

    @GET("/api/client-trainer/trainer-requests")
    suspend fun getPendingRequests(): List<ClientResponseDTO>

    @POST("/api/client-trainer/decision")
    suspend fun handleDecision(@Body decision: TrainerDecisionDTO): Response<ResponseBody>

    @GET("/api/client-trainer/active-clients")
    suspend fun getActiveClients(): List<ClientResponseDTO>

    @GET("/api/client-trainer/my-trainer")
    suspend fun getCurrentTrainer(): TrainerResponseDTO?

    @GET("/api/client-trainer/client/{clientId}/last-session")
    suspend fun getClientLastSession(@Path("clientId") clientId: UUID): ClientLastSessionSummaryDTO
}