package com.gymapp.mobile.domain.repository.impl

import com.gymapp.mobile.data.dto.stats.PersonalBestDTO
import com.gymapp.mobile.data.dto.stats.WeeklyActivityDTO
import com.gymapp.mobile.domain.repository.StatsRepository
import com.gymapp.mobile.network.RetrofitClient
import com.gymapp.mobile.network.StatsApi
import com.gymapp.mobile.ui.parseError

class StatsRepositoryImpl(private val api: StatsApi) : StatsRepository {

    override suspend fun getPersonalBests(): Result<List<PersonalBestDTO>> {
        return try {
            val response = RetrofitClient.statsApi.getPersonalBests()
            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!
                Result.success(data)
            } else {
                Result.failure(Exception(response.parseError()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getWeeklyActivity(): Result<WeeklyActivityDTO> {
        return try{
            val response = RetrofitClient.statsApi.getWeeklyActivity()
            if (response.isSuccessful && response.body() != null){
                Result.success(response.body()!!)
            }else{
                Result.failure(Exception(response.parseError()))
            }
        }catch(e: Exception){
            Result.failure(e)
        }
    }
}