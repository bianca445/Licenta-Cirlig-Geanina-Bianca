package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.CreateWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.DeleteWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.EditWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSelectionDTO
import com.gymapp.mobile.domain.repository.WorkoutRepository
import com.gymapp.mobile.network.WorkoutApi
import retrofit2.Response

class WorkoutRepositoryImpl(
    private val workoutApiService: WorkoutApi
) : WorkoutRepository {
    override suspend fun createWorkout(dto: CreateWorkoutRequestDTO) = workoutApiService.createWorkout(dto)

    override suspend fun searchExercises(dto: ExerciseSelectionDTO) = workoutApiService.searchExercises(dto)

    override suspend fun getUserWorkouts() = workoutApiService.getUserWorkouts()

    override suspend fun editWorkoutExercise(dto: EditWorkoutRequestDTO) = workoutApiService.editWorkoutExercise(dto)

    override suspend fun deleteWorkout(dto: DeleteWorkoutRequestDTO): Response<MessageResponse> {
        return workoutApiService.deleteWorkout(dto)
    }
}