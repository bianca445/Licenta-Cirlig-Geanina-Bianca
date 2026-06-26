package com.gymapp.mobile.data.dto.workout

data class CreateWorkoutRequestDTO(
    val name: String,
    val description: String,
    val workoutExerciseIds: List<Long>
)
