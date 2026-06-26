package com.gymapp.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymapp.mobile.data.dto.clientTrainer.AddTrainerRequestDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientLastSessionSummaryDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientResponseDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerDecisionDTO
import com.gymapp.mobile.data.dto.clientTrainer.TrainerResponseDTO
import com.gymapp.mobile.domain.repository.ClientTrainerRepository
import com.gymapp.mobile.domain.repository.impl.ClientTrainerRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ClientTrainerViewModel(
    private val repository: ClientTrainerRepository
) : ViewModel() {

    private val _lastSession = MutableStateFlow<ClientLastSessionSummaryDTO?>(null)
    val lastSession = _lastSession.asStateFlow()

    private val _showLastSessionDialog = MutableStateFlow(false)
    val showLastSessionDialog = _showLastSessionDialog.asStateFlow()

    private val _selectedClientId = MutableStateFlow<UUID?>(null)
    private val _currentTrainer = MutableStateFlow<TrainerResponseDTO?>(null)
    val currentTrainer = _currentTrainer.asStateFlow()
    private val _allTrainers = MutableStateFlow<List<TrainerResponseDTO>>(emptyList())
    val allTrainers = _allTrainers.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _isPending = MutableStateFlow(false)
    val isPending = _isPending.asStateFlow()

    private val _activeClients = MutableStateFlow<List<ClientResponseDTO>>(emptyList())
    val activeClients = _activeClients.asStateFlow()

    private val _pendingRequests = MutableStateFlow<List<ClientResponseDTO>>(emptyList())
    val pendingRequests = _pendingRequests.asStateFlow()

    init {
        checkTrainerStatus()
    }

    fun loadTrainerData() {
        viewModelScope.launch {
            try {
                _activeClients.value = repository.getActiveClients()
                _pendingRequests.value = repository.getPendingRequests()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load trainer data."
            }
        }
    }

    fun loadClientLastSession(clientId: UUID) {
        viewModelScope.launch {
            try {
                val result = repository.getClientLastSession(clientId)
                _lastSession.value = result.copy(
                    sessionDate = formatDate(result.sessionDate)
                )
                _showLastSessionDialog.value = true
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load last session"
            }
        }
    }

    private fun formatDate(raw: String): String {
        return try {
            val inputFormat = java.time.format.DateTimeFormatter.ISO_DATE_TIME
            val outputFormat = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")

            val date = java.time.LocalDateTime.parse(raw, inputFormat)
            date.toLocalDate().toString()
        } catch (e: Exception) {
            raw
        }
    }

    fun dismissLastSessionDialog() {
        _showLastSessionDialog.value = false
        _lastSession.value = null
    }

    fun handleDecision(clientId: UUID, accepted: Boolean) {
        viewModelScope.launch {
            try {
                val success = repository.handleDecision(TrainerDecisionDTO(clientId, accepted))
                if (success) {
                    loadTrainerData()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to process decision."
            }
        }
    }

    fun checkTrainerStatus() {
        viewModelScope.launch {
            try {
                val statusDto = repository.getClientStatus()
                if (statusDto != null) {
                    _currentTrainer.value = statusDto.trainer
                    _isPending.value = (statusDto.status == "PENDING")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to sync status."
            }
        }
    }

    fun loadAllTrainers() {
        viewModelScope.launch {
            try {
                _allTrainers.value = repository.getAllTrainers()
            } catch (e: Exception) {
                _errorMessage.value = "Could not load trainers."
            }
        }
    }

    fun sendRequest(trainerId: UUID) {
        _isPending.value = true
        viewModelScope.launch {
            try {
                val success = repository.sendRequest(AddTrainerRequestDTO(trainerId))
                if (success) {
                    _errorMessage.value = null
                } else {
                    _isPending.value = false
                    _errorMessage.value = "Server error: Request failed."
                }
            } catch (e: Exception) {
                _isPending.value = false
                _errorMessage.value = "Network error: ${e.localizedMessage}"
            }
        }
    }

    companion object {
        fun provideFactory(): ViewModelProvider.Factory = viewModelFactory{
            initializer {
                val repository = ClientTrainerRepositoryImpl(RetrofitClient.clientTrainerApi)
                ClientTrainerViewModel(repository)
            }
        }
    }
}