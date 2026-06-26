package com.gymapp.mobile.domain.repository

import com.gymapp.mobile.data.dto.stats.PersonalBestDTO
import com.gymapp.mobile.data.dto.stats.WeeklyActivityDTO

interface StatsRepository {
    suspend fun getPersonalBests(): Result<List<PersonalBestDTO>>
    suspend fun getWeeklyActivity(): Result<WeeklyActivityDTO>
}