package com.gymapp.mobile.data.dto.workout

data class StartWorkoutSessionResponseDTO(
    val sessionId: Long,
    val lastSessionSets: List<ExerciseSetResponseDTO>
)
