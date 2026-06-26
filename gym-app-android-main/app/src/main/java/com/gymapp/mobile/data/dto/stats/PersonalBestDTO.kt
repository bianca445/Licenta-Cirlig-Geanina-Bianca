package com.gymapp.mobile.data.dto.stats

data class PersonalBestDTO(
    val exerciseName: String,
    val muscleGroup: String,
    val maxWeight: Double,
    val reps: Int,
    val date: String
)
