package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.AddSetRequestDTO

interface ExerciseSetRepository {
    suspend fun addSet(dto: AddSetRequestDTO): Result<MessageResponse>
}