package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.CreateWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.DeleteWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.EditWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSearchResultDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSelectionDTO
import com.gymapp.mobile.data.dto.workout.WorkoutResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

interface WorkoutApi {
    @POST("/api/workouts/create")
    suspend fun createWorkout(@Body dto: CreateWorkoutRequestDTO): Response<Void>

    @POST("/api/workouts/search-exercises")
    suspend fun searchExercises(@Body dto: ExerciseSelectionDTO): Response<List<ExerciseSearchResultDTO>>

    @GET("/api/workouts/all")
    suspend fun getUserWorkouts(): Response<List<WorkoutResponseDTO>>

    @PATCH("/api/workouts/edit")
    suspend fun editWorkoutExercise(@Body dto: EditWorkoutRequestDTO): Response<WorkoutResponseDTO>

    @POST("/api/workouts/{workoutId}")
    suspend fun deleteWorkout(@Body dto: DeleteWorkoutRequestDTO): Response<MessageResponse>
}