package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.CreateWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.DeleteWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.EditWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSearchResultDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSelectionDTO
import com.gymapp.mobile.data.dto.workout.WorkoutResponseDTO
import retrofit2.Response

interface WorkoutRepository {
    suspend fun createWorkout(dto: CreateWorkoutRequestDTO): Response<Void>
    suspend fun searchExercises(dto: ExerciseSelectionDTO): Response<List<ExerciseSearchResultDTO>>
    suspend fun getUserWorkouts(): Response<List<WorkoutResponseDTO>>
    suspend fun editWorkoutExercise(dto: EditWorkoutRequestDTO): Response<WorkoutResponseDTO>
    suspend fun deleteWorkout(dto: DeleteWorkoutRequestDTO): Response<MessageResponse>
}