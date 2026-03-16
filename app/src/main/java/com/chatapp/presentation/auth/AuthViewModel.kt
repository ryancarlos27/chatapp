package com.chatapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading : Boolean = false,
    val error     : String? = null,
    val success   : Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean> = MutableStateFlow(authRepository.isLoggedIn).asStateFlow()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) = viewModelScope.launch {
        _uiState.value = AuthUiState(isLoading = true)
        val result = authRepository.loginWithEmail(email, password)
        _uiState.value = if (result.isSuccess) AuthUiState(success = true)
                         else AuthUiState(error = result.exceptionOrNull()?.localizedMessage)
    }

    fun register(email: String, password: String, name: String) = viewModelScope.launch {
        _uiState.value = AuthUiState(isLoading = true)
        val result = authRepository.registerWithEmail(email, password, name)
        _uiState.value = if (result.isSuccess) AuthUiState(success = true)
                         else AuthUiState(error = result.exceptionOrNull()?.localizedMessage)
    }

    fun loginWithGoogle(idToken: String) = viewModelScope.launch {
        _uiState.value = AuthUiState(isLoading = true)
        val result = authRepository.loginWithGoogle(idToken)
        _uiState.value = if (result.isSuccess) AuthUiState(success = true)
                         else AuthUiState(error = result.exceptionOrNull()?.localizedMessage)
    }

    fun sendPasswordReset(email: String) = viewModelScope.launch {
        _uiState.value = AuthUiState(isLoading = true)
        val result = authRepository.sendPasswordReset(email)
        _uiState.value = if (result.isSuccess) AuthUiState(success = true)
                         else AuthUiState(error = result.exceptionOrNull()?.localizedMessage)
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}
