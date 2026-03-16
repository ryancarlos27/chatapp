package com.chatapp.presentation.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatapp.data.model.User
import com.chatapp.data.repository.AuthRepository
import com.chatapp.data.repository.ChatRepository
import com.chatapp.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val chatRepo : ChatRepository,
    private val userRepo : UserRepository,
    private val authRepo : AuthRepository
) : ViewModel() {

    val currentUid: String get() = authRepo.currentUser?.uid ?: ""

    private val _allUsers      = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    private val _selected      = MutableStateFlow<Set<String>>(emptySet())
    val selected: StateFlow<Set<String>> = _selected.asStateFlow()

    private val _isLoading     = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _createdConvId = MutableStateFlow<String?>(null)
    val createdConvId: StateFlow<String?> = _createdConvId.asStateFlow()

    init { loadUsers() }

    private fun loadUsers() = viewModelScope.launch {
        _allUsers.value = userRepo.searchUsers("").filter { it.uid != currentUid }
    }

    fun toggleUser(uid: String) {
        _selected.update { if (it.contains(uid)) it - uid else it + uid }
    }

    fun createGroup(name: String) = viewModelScope.launch {
        if (name.isBlank() || _selected.value.isEmpty()) return@launch
        _isLoading.value = true
        val members = (_selected.value + currentUid).toList()
        val convId  = chatRepo.createGroup(name, members, currentUid, photoUrl = "")
        _createdConvId.value = convId
        _isLoading.value = false
    }
}
