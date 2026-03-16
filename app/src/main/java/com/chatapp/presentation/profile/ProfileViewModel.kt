package com.chatapp.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatapp.data.model.User
import com.chatapp.data.repository.AuthRepository
import com.chatapp.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepo : AuthRepository,
    private val userRepo : UserRepository
) : ViewModel() {

    val currentUid: String get() = authRepo.currentUser?.uid ?: ""

    private val _user      = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init { loadProfile() }

    private fun loadProfile() = viewModelScope.launch {
        userRepo.getUserFlow(currentUid).collect { _user.value = it }
    }

    fun updateProfile(name: String, status: String) = viewModelScope.launch {
        _isLoading.value = true
        try {
            val currentPhoto = _user.value?.photoUrl ?: ""
            userRepo.updateProfile(currentUid, name, currentPhoto, status)
        } catch (e: Exception) {
            _error.value = e.localizedMessage
        } finally {
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch { userRepo.setOnline(currentUid, false) }
        authRepo.logout()
    }

    fun clearError() { _error.value = null }
}
