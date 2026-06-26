package com.gymapp.mobile.domain.model

data class Workout(
    val id: Long,
    val name: String,
    val description: String,
    val exercises: List<Exercise>
)
