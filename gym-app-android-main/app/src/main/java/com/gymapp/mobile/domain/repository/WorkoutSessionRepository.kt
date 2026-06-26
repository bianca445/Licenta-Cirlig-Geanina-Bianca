package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.FinishSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartWorkoutSessionResponseDTO

interface WorkoutSessionRepository {
    suspend fun startSession(dto: StartSessionRequestDTO): Result<StartWorkoutSessionResponseDTO>
    suspend fun finishSession(dto: FinishSessionRequestDTO): Result<MessageResponse>
}