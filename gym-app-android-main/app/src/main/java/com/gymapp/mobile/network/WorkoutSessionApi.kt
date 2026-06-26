package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.FinishSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartWorkoutSessionResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface WorkoutSessionApi {
    @POST("/api/sessions/start")
    suspend fun startSession(@Body request: StartSessionRequestDTO): Response<StartWorkoutSessionResponseDTO>

    @POST("/api/sessions/finish")
    suspend fun finishSession(@Body request: FinishSessionRequestDTO): Response<MessageResponse>
}