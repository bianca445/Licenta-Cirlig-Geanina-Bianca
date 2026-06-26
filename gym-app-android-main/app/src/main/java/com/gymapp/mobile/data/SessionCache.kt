package com.gymapp.mobile.data

import com.gymapp.mobile.data.dto.workout.ExerciseSetResponseDTO
import com.gymapp.mobile.data.dto.workout.WorkoutResponseDTO

object SessionCache {
    var lastSessionSets: List<ExerciseSetResponseDTO>? = null
    var currentWorkout: WorkoutResponseDTO? = null
    var activeSessionId: Long? = null

    fun clearLastSessionSets() {
        lastSessionSets = null
    }

    fun clearCurrentWorkout() {
        currentWorkout = null
    }

    fun clearActiveSessionId() {
        activeSessionId = null
    }
}
