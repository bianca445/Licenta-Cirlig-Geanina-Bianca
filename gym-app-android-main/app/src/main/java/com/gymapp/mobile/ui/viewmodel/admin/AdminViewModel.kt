package com.gymapp.mobile.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymapp.mobile.data.dto.AdminSubscriptionDTO
import com.gymapp.mobile.data.dto.UserResponseDTO
import com.gymapp.mobile.domain.repository.AdminRepository
import com.gymapp.mobile.domain.repository.impl.AdminRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AdminViewModel(
    private val repository: AdminRepository
) : ViewModel() {
    private val _subscriptions = MutableStateFlow<List<AdminSubscriptionDTO>>(emptyList())
    val subscriptions: StateFlow<List<AdminSubscriptionDTO>> = _subscriptions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _usersWithoutSub = MutableStateFlow<List<UserResponseDTO>>(emptyList())
    val usersWithoutSub: StateFlow<List<UserResponseDTO>> = _usersWithoutSub

    private val _trainers = MutableStateFlow<List<UserResponseDTO>>(emptyList())
    val trainers: StateFlow<List<UserResponseDTO>> = _trainers


    fun fetchSubscriptions(status: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _subscriptions.value = repository.getAllSubscriptions(status)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to fetch subscriptions"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun approveCashPayment(id: UUID) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.approveCashPayment(id)
                val freshList = repository.getAllSubscriptions(null)
                _subscriptions.value = ArrayList(freshList)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to approve payment"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSubscription(id: UUID) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.deleteSubscription(id)
                val freshList = repository.getAllSubscriptions(null)
                _subscriptions.value = ArrayList(freshList)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to delete subscription"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchTrainers() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _trainers.value = repository.getTrainers()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load trainers: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchUsersWithoutSubscription() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _usersWithoutSub.value = repository.getUsersWithoutSubscription()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load users"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun promoteToTrainer(id: UUID) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.promoteToTrainer(id)
                fetchTrainers()
                fetchUsersWithoutSubscription()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to promote user: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }


    companion object {
        fun provideFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AdminRepositoryImpl(RetrofitClient.adminApi)
                AdminViewModel(repository)
            }
        }
    }
}