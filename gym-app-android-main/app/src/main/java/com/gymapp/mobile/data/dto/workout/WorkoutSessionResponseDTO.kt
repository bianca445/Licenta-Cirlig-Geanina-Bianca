package com.gymapp.mobile.data.dto.workout

import java.time.LocalDateTime

data class WorkoutSessionResponseDTO(
    val id: Long,
    val workoutId: Long,
    val date: LocalDateTime,
    val durationMinutes: Int?

)
