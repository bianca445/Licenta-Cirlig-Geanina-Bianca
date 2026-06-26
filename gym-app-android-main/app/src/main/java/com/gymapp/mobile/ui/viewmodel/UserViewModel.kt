package com.gymapp.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymapp.mobile.data.SessionManager
import com.gymapp.mobile.data.dto.ErrorResponse
import com.gymapp.mobile.data.dto.SubscriptionResponseDTO
import com.gymapp.mobile.data.dto.UpdateUserRequest
import com.gymapp.mobile.data.dto.UserLoginDTO
import com.gymapp.mobile.data.dto.UserRegistrationDTO
import com.gymapp.mobile.data.mapper.toDomain
import com.gymapp.mobile.domain.model.User
import com.gymapp.mobile.domain.repository.SubscriptionRepository
import com.gymapp.mobile.domain.repository.UserRepository
import com.gymapp.mobile.domain.repository.impl.SubscriptionRepositoryImpl
import com.gymapp.mobile.domain.repository.impl.UserRepositoryImpl
import com.gymapp.mobile.network.RetrofitClient
import com.gymapp.mobile.ui.isValidEmail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlinx.serialization.json.Json
import java.util.UUID

sealed class UiState{
    object Idle : UiState()
    object Loading : UiState()
    data class SuccessLogin(val user: User, val isActive: String) : UiState()
    object SuccessRegistration : UiState()
    data class Error(val message: String) : UiState()
}

class UserViewModel(
    private val repository: UserRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _loginState = MutableStateFlow<UiState>(UiState.Idle)
    val loginState: StateFlow<UiState> = _loginState

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser
    private val _subscription = MutableStateFlow<SubscriptionResponseDTO?>(null)
    val subscription: StateFlow<SubscriptionResponseDTO?> = _subscription

    private val _updateState = MutableStateFlow<UiState>(UiState.Idle)
    val updateState: StateFlow<UiState> = _updateState

    fun performLogout() {
        sessionManager.clearSession()
        _currentUser.value = null
        _subscription.value = null
        _loginState.value = UiState.Idle
        _updateState.value = UiState.Idle
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun onLoginSuccess(user: User) {
        _currentUser.value = user
    }

    init{
        if(sessionManager.getToken() != null){
            fetchCurrentUser()
        }
    }

    fun fetchCurrentUser(){
        viewModelScope.launch {
            try{
                val userResponse = repository.getCurrentUser()
                _currentUser.value = userResponse.toDomain()
            } catch (e: Exception){
                sessionManager.clearSession()
                _currentUser.value = null
            }
        }
    }
    fun fetchSubscription() {
        viewModelScope.launch {
            try {
                _subscription.value = subscriptionRepository.getCurrentSubscription()
            } catch (e: Exception) {
                _subscription.value = null
            }
        }
    }

    private fun parseError(e: Exception): String{
        return if(e is HttpException){
            val errorJson = e.response()?.errorBody()?.string()
            try{
                if (!errorJson.isNullOrEmpty()) {
                    Json.decodeFromString<ErrorResponse>(errorJson).message
                } else{
                    "Server error"
                }
            }catch (ex: Exception){
                "Login or registration failed"
            }

        }else {
            e.message ?: "Error"
        }
    }

    fun login(email: String, password: String){

        _loginState.value = UiState.Idle
        if(!isValidEmail(email) || password.length < 8){
            _loginState.value = UiState.Error("Invalid input")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            try{
                val loginResponse = repository.login(UserLoginDTO(email, password))
                sessionManager.saveToken(loginResponse.token)
                sessionManager.saveRole(loginResponse.user.role.toString())
                sessionManager.saveIsActive(loginResponse.isActive ?: "NONE")

                _loginState.value = UiState.SuccessLogin(loginResponse.user.toDomain(), loginResponse.isActive)
            }catch (e: Exception){
                _loginState.value = UiState.Error(parseError(e))

            }
        }
    }

    fun register(registrationData: UserRegistrationDTO) {

        if (registrationData.password != registrationData.confirmPassword) {
            _loginState.value = UiState.Error("Passwords do not match")
            return
        }
        if (registrationData.password.length < 8) {
            _loginState.value = UiState.Error("Password must be at least 8 characters")
            return
        }

        val cleanedData = registrationData.copy(
            email = registrationData.email.trim(),
            firstName = registrationData.firstName.trim(),
            lastName = registrationData.lastName.trim()
        )

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            try {
                repository.register(cleanedData)
                _loginState.value = UiState.SuccessRegistration
            } catch (e: Exception){
                _loginState.value = UiState.Error(parseError(e))
            }
        }
    }

    fun updateUser(userId: UUID, request: UpdateUserRequest){
        viewModelScope.launch {
            _updateState.value = UiState.Loading
            try{
                val updatedUser = repository.updateUser(userId, request)
                _currentUser.value = updatedUser.toDomain()
                _updateState.value = UiState.SuccessRegistration
            }catch (e: Exception){
                _updateState.value = UiState.Error(parseError(e))
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = UiState.Idle
    }

    companion object {
        fun provideFactory(sessionManager: SessionManager): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = UserRepositoryImpl(RetrofitClient.userApi)
                val subscriptionRepository = SubscriptionRepositoryImpl(RetrofitClient.subscriptionApi)
                UserViewModel(repository,subscriptionRepository, sessionManager)
            }
        }
    }

}