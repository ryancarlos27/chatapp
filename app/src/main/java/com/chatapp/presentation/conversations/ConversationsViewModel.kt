package com.chatapp.presentation.conversations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatapp.data.model.Conversation
import com.chatapp.data.model.User
import com.chatapp.data.repository.AuthRepository
import com.chatapp.data.repository.ChatRepository
import com.chatapp.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationsViewModel @Inject constructor(
    private val chatRepo: ChatRepository,
    private val userRepo: UserRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    val currentUid: String get() = authRepo.currentUser?.uid ?: ""
    val currentUser: StateFlow<User?> = flow {
        emit(userRepo.getUser(currentUid))
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filtered: StateFlow<List<Conversation>> = combine(_conversations, _searchQuery) { list, q ->
        if (q.isBlank()) list
        else list.filter {
            val name = if (it.isGroup) it.groupName else it.otherUser?.name ?: ""
            name.contains(q, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadConversations()
        setOnline(true)
    }

    private fun loadConversations() = viewModelScope.launch {
        chatRepo.getConversations(currentUid).collect { convs ->
            // Hydrate each 1-to-1 conversation with the other user's profile
            val hydrated = convs.map { conv ->
                if (!conv.isGroup) {
                    val otherId = conv.participants.firstOrNull { it != currentUid } ?: ""
                    val other   = userRepo.getUser(otherId)
                    conv.copy(otherUser = other)
                } else conv
            }
            _conversations.value = hydrated
        }
    }

    fun setOnline(online: Boolean) = viewModelScope.launch {
        userRepo.setOnline(currentUid, online)
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch { userRepo.setOnline(currentUid, false) }
    }
}
