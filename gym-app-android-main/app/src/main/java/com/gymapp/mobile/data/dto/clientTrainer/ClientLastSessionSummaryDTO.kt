package com.gymapp.mobile.data.dto.clientTrainer

data class ClientLastSessionSummaryDTO(
    val sessionDate: String,
    val durationMinutes: Int,
    val workoutName: String,
    val exercises: List<SimpleExerciseDTO>
)
