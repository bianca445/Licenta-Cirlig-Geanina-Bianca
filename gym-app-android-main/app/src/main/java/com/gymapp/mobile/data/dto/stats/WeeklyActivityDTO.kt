package com.gymapp.mobile.data.dto.stats

data class WeeklyActivityDTO(
    val currentWeek: Map<String, Long>,
    val previousWeek: Map<String, Long>
)
