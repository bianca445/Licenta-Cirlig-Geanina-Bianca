package com.gymapp.mobile.data.mapper

import com.gymapp.mobile.data.dto.SubscriptionResponseDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSearchResultDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSetResponseDTO
import com.gymapp.mobile.data.dto.workout.WorkoutResponseDTO
import com.gymapp.mobile.data.dto.workout.WorkoutSessionResponseDTO
import com.gymapp.mobile.domain.model.Exercise
import com.gymapp.mobile.domain.model.ExerciseSet
import com.gymapp.mobile.domain.model.MuscleGroup
import com.gymapp.mobile.domain.model.Subscription
import com.gymapp.mobile.domain.model.User
import com.gymapp.mobile.domain.model.Workout
import com.gymapp.mobile.domain.model.WorkoutSession
import java.time.LocalDateTime

fun UserResponseDTO.toDomain(): User{
    return User(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        role = this.role,
        createdAt = try {
            LocalDateTime.parse(this.createdAt)}
        catch (e: Exception) { null }
    )
}

fun SubscriptionResponseDTO.toDomain(): Subscription {
    return Subscription(
        startDate = this.startDate,
        endDate = this.endDate,
        status = this.status,
        type = this.type
    )
}

fun WorkoutResponseDTO.toDomain(): Workout {
    return Workout(
        id = this.id,
        name = this.name,
        description = this.description,
        exercises = this.workoutExercises.map { it.toDomain() }
    )
}

fun ExerciseSearchResultDTO.toDomain(): Exercise {
    return Exercise(
        id = this.id,
        name = this.name,
        muscleGroup = MuscleGroup.fromString(this.muscleGroup) ?: MuscleGroup.CHEST
    )
}

fun WorkoutSessionResponseDTO.toDomain(): WorkoutSession {
    return WorkoutSession(
        id = this.id,
        workoutId = this.workoutId,
        date = this.date,
        durationMinutes = this.durationMinutes ?: 0
    )
}

fun ExerciseSetResponseDTO.toDomain(): ExerciseSet {
    return ExerciseSet(
        id = this.id,
        sessionId = this.sessionId,
        workoutExerciseId = this.workoutExerciseId,
        setNumber = this.setNumber,
        reps = this.reps,
        weight = this.weight
    )
}

