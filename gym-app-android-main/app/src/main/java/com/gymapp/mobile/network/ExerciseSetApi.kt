package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.MessageResponse
import com.gymapp.mobile.data.dto.workout.AddSetRequestDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ExerciseSetApi {
    @POST("/api/sets/add")
    suspend fun addSet(@Body request: AddSetRequestDTO): Response<MessageResponse>
}