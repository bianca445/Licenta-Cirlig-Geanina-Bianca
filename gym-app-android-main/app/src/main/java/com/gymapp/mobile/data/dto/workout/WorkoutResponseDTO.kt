package com.gymapp.mobile.data.dto.workout

data class WorkoutResponseDTO(
    val id: Long,
    val name: String,
    val description: String,
    val workoutExercises: List<ExerciseSearchResultDTO>
)
