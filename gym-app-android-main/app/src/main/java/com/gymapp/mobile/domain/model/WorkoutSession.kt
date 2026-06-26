package com.gymapp.mobile.domain.model

import java.time.LocalDateTime

data class WorkoutSession(
    val id: Long,
    val workoutId: Long,
    val date: LocalDateTime,
    val durationMinutes: Int
)
