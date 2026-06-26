package com.gymapp.mobile.data.dto.workout

import com.google.gson.annotations.SerializedName

data class EditWorkoutRequestDTO(
    val workoutId: Long,
    val exerciseId: Long,
    @SerializedName("adding") val isAdding: Boolean
)
