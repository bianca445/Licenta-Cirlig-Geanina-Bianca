package com.gymapp.mobile.data.dto.workout

data class ExerciseSetResponseDTO(
    val id: Long,
    val sessionId: Long,
    val workoutExerciseId: Long,
    val setNumber: Int,
    val reps: Int,
    val weight: Double
)
