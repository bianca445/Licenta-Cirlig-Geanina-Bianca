package com.gymapp.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymapp.mobile.data.SessionManager
import com.gymapp.mobile.data.dto.SubscriptionRequestDTO
import com.gymapp.mobile.data.mapper.toDomain
import com.gymapp.mobile.domain.model.User
import com.gymapp.mobile.domain.repository.SubscriptionRepository
import com.gymapp.mobile.domain.repository.impl.SubscriptionRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SubscriptionUiEvent {
    object Idle : SubscriptionUiEvent()
    data class SuccessStripe(val clientSecret: String) : SubscriptionUiEvent()
    object SuccessCash : SubscriptionUiEvent()
}

class SubscriptionViewModel(
    private val repository: SubscriptionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _uiEvent = MutableStateFlow<SubscriptionUiEvent>(SubscriptionUiEvent.Idle)
    val uiEvent: StateFlow<SubscriptionUiEvent> = _uiEvent

    private val _status = MutableStateFlow("NONE")
    val status: StateFlow<String> = _status
    private val _canPurchase = MutableStateFlow(true)
    val canPurchase: StateFlow<Boolean> = _canPurchase

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser


    fun checkSubscriptionStatus() {
        if (sessionManager.getToken() == null) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getCurrentSubscription()
                val subscription = response.toDomain()
                _status.value = subscription.status?.trim() ?: "NONE"

                _canPurchase.value = (_status.value != "ACTIVE" && _status.value != "PENDING")
            } catch (e: Exception) {
                _status.value = "NONE"
                _canPurchase.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun purchase(type: String, method: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val response = repository.purchaseSubscription(SubscriptionRequestDTO(type, method))

                if (method == "STRIPE") {
                    _uiEvent.value = SubscriptionUiEvent.SuccessStripe(response.clientSecret ?: "")
                } else if (method == "CASH") {
                    _uiEvent.value = SubscriptionUiEvent.SuccessCash
                }

                _canPurchase.value = false

            } catch (e: Exception) {
                _error.value = "processing error: ${e.message}"
            } finally {
                _isLoading.value = false
            }

        }
    }

    fun resetEvent() {
        _uiEvent.value = SubscriptionUiEvent.Idle
    }

    companion object {
        fun provideFactory(sessionManager: SessionManager): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val repository = SubscriptionRepositoryImpl(RetrofitClient.subscriptionApi)
                    SubscriptionViewModel(repository, sessionManager)
                }
            }
    }
}