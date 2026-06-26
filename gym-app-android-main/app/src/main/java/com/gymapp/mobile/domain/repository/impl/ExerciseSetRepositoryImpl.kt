package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.AddSetRequestDTO
import com.gymapp.mobile.domain.repository.ExerciseSetRepository
import com.gymapp.mobile.network.ExerciseSetApi
import com.gymapp.mobile.ui.parseError

class ExerciseSetRepositoryImpl(private val api: ExerciseSetApi) : ExerciseSetRepository {
    override suspend fun addSet(dto: AddSetRequestDTO): Result<MessageResponse> {
        return try {
            val response = api.addSet(dto)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.parseError()))            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}