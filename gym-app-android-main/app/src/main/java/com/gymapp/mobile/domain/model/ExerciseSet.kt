package com.gymapp.mobile.domain.model

data class ExerciseSet(
    val id: Long,
    val sessionId: Long,
    val workoutExerciseId: Long,
    val setNumber: Int,
    val reps: Int,
    val weight: Double
)
