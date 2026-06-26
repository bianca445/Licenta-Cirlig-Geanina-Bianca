package com.gymapp.mobile.network

import com.gymapp.mobile.data.dto.stats.PersonalBestDTO
import com.gymapp.mobile.data.dto.stats.WeeklyActivityDTO
import retrofit2.Response
import retrofit2.http.GET

interface StatsApi {
    @GET("/api/stats/personal-bests")
    suspend fun getPersonalBests(): Response<List<PersonalBestDTO>>

    @GET("/api/stats/weekly-activity")
    suspend fun getWeeklyActivity(): Response<WeeklyActivityDTO>
}