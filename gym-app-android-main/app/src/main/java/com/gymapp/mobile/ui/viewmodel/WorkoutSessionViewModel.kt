package com.gymapp.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymapp.mobile.data.SessionCache
import com.gymapp.mobile.data.dto.workout.AddSetRequestDTO
import com.gymapp.mobile.data.dto.workout.FinishSessionRequestDTO
import com.gymapp.mobile.domain.repository.ExerciseSetRepository
import com.gymapp.mobile.domain.repository.WorkoutSessionRepository
import com.gymapp.mobile.domain.repository.impl.ExerciseSetRepositoryImpl
import com.gymapp.mobile.domain.repository.impl.WorkoutSessionRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkoutSessionViewModel(
    private val sessionId: Long,
    private val exerciseRepository: ExerciseSetRepository,
    private val workoutSessionRepository: WorkoutSessionRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun addSet(workoutExerciseId: Long, setNumber: Int, reps: Int, weight: Double) {
        val sessionId = SessionCache.activeSessionId

        if (sessionId == null) {
            _errorMessage.value = "No active session found"
            return
        }
        viewModelScope.launch {
            val dto = AddSetRequestDTO(sessionId, workoutExerciseId, setNumber, reps, weight)
            val result = exerciseRepository.addSet(dto)

            result.onFailure {
                _errorMessage.value = "Failed to save set: ${it.message}"
            }
        }
    }

    fun finishSession() {
        viewModelScope.launch {
            _isLoading.value = true
            val dto = FinishSessionRequestDTO(sessionId)
            val result = workoutSessionRepository.finishSession(dto)

            result.onSuccess {
                SessionCache.clearActiveSessionId()
                SessionCache.clearLastSessionSets()
                _isLoading.value = false
            }
            result.onFailure {
                _errorMessage.value = "Failed to finish session: ${it.message}"
                _isLoading.value = false
            }
        }
    }

    companion object {
        fun provideFactory(sessionId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val exerciseRepository = ExerciseSetRepositoryImpl(RetrofitClient.exerciseSetApi)
                val workoutSessionRepository =
                    WorkoutSessionRepositoryImpl(RetrofitClient.workoutSessionApi)

                WorkoutSessionViewModel(
                    sessionId,
                    exerciseRepository,
                    workoutSessionRepository
                )
            }
        }
    }
}