package com.gymapp.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymapp.mobile.data.dto.stats.PersonalBestDTO
import com.gymapp.mobile.data.dto.stats.WeeklyActivityDTO
import com.gymapp.mobile.domain.model.MuscleGroup
import com.gymapp.mobile.domain.repository.StatsRepository
import com.gymapp.mobile.domain.repository.impl.StatsRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StatsViewModel (private val repository: StatsRepository) : ViewModel(){

    private var allStats = listOf<PersonalBestDTO>()

    private val _stats = MutableStateFlow<List<PersonalBestDTO>>(emptyList())
    val stats: StateFlow<List<PersonalBestDTO>> = _stats

    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscleGroup: StateFlow<MuscleGroup?> = _selectedMuscleGroup

    private val _weeklyActivity = MutableStateFlow<WeeklyActivityDTO?>(null)
    val weeklyActivity: StateFlow<WeeklyActivityDTO?> = _weeklyActivity

    private val _selectedWeek = MutableStateFlow("current")
    val selectedWeek: StateFlow<String> = _selectedWeek

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        loadData()
    }

    private fun loadData() {
        loadPersonalBests()
        loadWeeklyActivity()
    }

    fun loadPersonalBests(){
        viewModelScope.launch {
            _isLoading.value = true
            repository.getPersonalBests()
                .onSuccess { data ->
                    allStats = data
                    _errorMessage.value = null
                    applyFilter()
                }
                .onFailure { error ->
                    _errorMessage.value = error.message
                }
            _isLoading.value = false
        }
    }

    fun loadWeeklyActivity() {
        viewModelScope.launch {
            repository.getWeeklyActivity()
                .onSuccess { data ->
                    _weeklyActivity.value = data
                }
                .onFailure { error ->
                }
        }
    }

    fun filterByMuscleGroup(group: MuscleGroup?) {
        _selectedMuscleGroup.value = group
        applyFilter()
    }

    fun setWeekFilter(week: String) {
        _selectedWeek.value = week
    }

    private fun applyFilter() {
        val currentSelected = _selectedMuscleGroup.value

        _stats.value = if (currentSelected == null) {
            allStats
        } else {
            val filtered = allStats.filter {
                it.muscleGroup.equals(currentSelected.displayName, ignoreCase = true)
            }
            filtered
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun refresh() {
        loadData()
    }

    companion object {
        fun provideFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = StatsRepositoryImpl(RetrofitClient.statsApi)
                StatsViewModel(repository)
            }
        }
    }
}