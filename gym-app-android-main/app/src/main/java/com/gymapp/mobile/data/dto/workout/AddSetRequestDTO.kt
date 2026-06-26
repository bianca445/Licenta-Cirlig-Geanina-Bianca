package com.gymapp.mobile.data.dto.workout

data class AddSetRequestDTO(
    val sessionId: Long,
    val workoutExerciseId: Long,
    val setNumber: Int,
    val reps: Int,
    val weight: Double
)
