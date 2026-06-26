package com.gymapp.mobile.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.gson.Gson
import com.gymapp.mobile.data.SessionCache
import com.gymapp.mobile.data.dto.ErrorResponse
import com.gymapp.mobile.data.dto.workout.CreateWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.DeleteWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.EditWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSearchResultDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSelectionDTO
import com.gymapp.mobile.data.dto.workout.StartSessionRequestDTO
import com.gymapp.mobile.data.dto.workout.StartWorkoutSessionResponseDTO
import com.gymapp.mobile.data.dto.workout.WorkoutResponseDTO
import com.gymapp.mobile.domain.repository.WorkoutRepository
import com.gymapp.mobile.domain.repository.WorkoutSessionRepository
import com.gymapp.mobile.domain.repository.impl.WorkoutRepositoryImpl
import com.gymapp.mobile.domain.repository.impl.WorkoutSessionRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response

sealed class WorkoutUiState {
    object Idle : WorkoutUiState()
    object Loading : WorkoutUiState()
    data class SuccessList(val workouts: List<WorkoutResponseDTO>) : WorkoutUiState()
    data class SuccessSingle(val workout: WorkoutResponseDTO) : WorkoutUiState()
    data class SuccessSearchResults(val exercises: List<ExerciseSearchResultDTO>) : WorkoutUiState()
    data class Error(val message: String) : WorkoutUiState()
    data class SuccessMessage(val message: String) : WorkoutUiState()
}

class WorkoutViewModel(
    private val repository: WorkoutRepository,
    private val workoutSessionRepository: WorkoutSessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WorkoutUiState>(WorkoutUiState.Idle)
    val uiState: StateFlow<WorkoutUiState> = _uiState

    private fun <T> parseError(response: Response<T>?): String {
        return try {
            val errorJson = response?.errorBody()?.string()
            if (!errorJson.isNullOrEmpty()) {
                val error = Gson().fromJson(errorJson, ErrorResponse::class.java)
                error.message
            } else {
                "Unknown server error"
            }
        } catch (e: Exception) {
            "An unexpected error occurred"
        }
    }

    fun getUserWorkouts() {
        viewModelScope.launch {
            _uiState.value = WorkoutUiState.Loading
            try {
                val response = repository.getUserWorkouts()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = WorkoutUiState.SuccessList(response.body()!!)
                } else {
                    _uiState.value = WorkoutUiState.Error(parseError(response))
                }
            } catch (e: Exception) {
                _uiState.value = WorkoutUiState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun createWorkout(dto: CreateWorkoutRequestDTO) {
        viewModelScope.launch {
            try {
                repository.createWorkout(dto)
                getUserWorkouts()
            } catch (e: Exception) {
                _uiState.value = WorkoutUiState.Error("Failed to save workout")
            }
        }
    }

    fun searchExercises(dto: ExerciseSelectionDTO) {
        viewModelScope.launch {
            try {
                val response = repository.searchExercises(dto)
                if (response.isSuccessful) {
                    _uiState.value =
                        WorkoutUiState.SuccessSearchResults(response.body() ?: emptyList())
                } else {
                    _uiState.value = WorkoutUiState.Error(parseError(response))
                }
            } catch (e: Exception) {
                _uiState.value = WorkoutUiState.Error("Search failed")
            }
        }
    }

    fun editWorkoutExercise(dto: EditWorkoutRequestDTO) {
        viewModelScope.launch {
            _uiState.value = WorkoutUiState.Loading
            try {
                val response = repository.editWorkoutExercise(dto)
                if (response.isSuccessful && response.body() != null) {
                    getUserWorkouts()
                } else {
                    _uiState.value = WorkoutUiState.Error(parseError(response))
                }
            } catch (e: Exception) {
                _uiState.value = WorkoutUiState.Error(e.message ?: "Edit failed")
            }
        }
    }

    fun deleteWorkout(workoutId: Long) {
        viewModelScope.launch {
            try {
                val request = DeleteWorkoutRequestDTO(workoutId = workoutId)
                val response = repository.deleteWorkout(request)
                if (response.isSuccessful && response.body() != null) {
                    val message = response.body()!!.message
                    _uiState.value = WorkoutUiState.SuccessMessage(message)
                    getUserWorkouts()
                } else {
                    _uiState.value = WorkoutUiState.Error(parseError(response))
                }
            } catch (e: Exception) {
                _uiState.value = WorkoutUiState.Error("Delete failed")
            }
        }
    }

    fun startSession(workoutId: Long, onNavigate: (StartWorkoutSessionResponseDTO) -> Unit) {
        viewModelScope.launch {
            _uiState.value = WorkoutUiState.Loading
            val result = workoutSessionRepository.startSession(StartSessionRequestDTO(workoutId))

            result.onSuccess { response ->
                _uiState.value = WorkoutUiState.Idle

                SessionCache.activeSessionId = response.sessionId
                SessionCache.lastSessionSets = response.lastSessionSets

                onNavigate(response)
            }.onFailure { error ->
                _uiState.value = WorkoutUiState.Error(error.message ?: "Failed to start session")
            }
        }
    }

    fun resetError() {
        _uiState.value = WorkoutUiState.Idle
    }

    fun clearSearchResults() {
        _uiState.value = WorkoutUiState.SuccessSearchResults(emptyList())
    }

    companion object {
        fun provideFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val workoutRepository = WorkoutRepositoryImpl(RetrofitClient.workoutApi)
                val workoutSessionRepository =
                    WorkoutSessionRepositoryImpl(RetrofitClient.workoutSessionApi)
                WorkoutViewModel(workoutRepository, workoutSessionRepository)
            }
        }
    }
}