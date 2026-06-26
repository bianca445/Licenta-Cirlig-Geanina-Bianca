package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.FinishSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartWorkoutSessionResponseDTO
import com.gymapp.mobile.domain.repository.WorkoutSessionRepository
import com.gymapp.mobile.network.WorkoutSessionApi
import com.gymapp.mobile.ui.parseError

class WorkoutSessionRepositoryImpl(private val api: WorkoutSessionApi) : WorkoutSessionRepository {
    override suspend fun startSession(dto: StartSessionRequestDTO): Result<StartWorkoutSessionResponseDTO> {
        return try {
            val response = api.startSession(dto)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.parseError()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun finishSession(dto: FinishSessionRequestDTO): Result<MessageResponse> {
        return try {
            val response = api.finishSession(dto)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.parseError()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
