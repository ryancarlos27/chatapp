package com.chatapp.presentation.chat

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatapp.data.model.Message
import com.chatapp.data.model.MessageType
import com.chatapp.data.repository.AuthRepository
import com.chatapp.data.repository.ChatRepository
import com.chatapp.data.repository.UserRepository
import com.chatapp.util.AudioRecorder
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages      : List<Message> = emptyList(),
    val pinnedMessage : Message?      = null,
    val isLoading     : Boolean       = false,
    val error         : String?       = null,
    val isRecording   : Boolean       = false,
    val infoMessage   : String?       = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepo : ChatRepository,
    private val userRepo : UserRepository,
    private val authRepo : AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val currentUid: String get() = authRepo.currentUser?.uid ?: ""

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredMessages: StateFlow<List<Message>> = combine(_uiState, _searchQuery) { state, q ->
        if (q.isBlank()) state.messages
        else state.messages.filter { it.content.contains(q, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private var conversationId: String = ""
    private var myName: String         = ""
    private var myPhoto: String        = ""

    private val audioRecorder = AudioRecorder(context)

    fun init(convId: String, recipientId: String, isGroup: Boolean) {
        if (convId.isNotBlank()) {
            conversationId = convId
            loadMessages()
            loadPinnedMessage()
        } else if (recipientId.isNotBlank()) {
            viewModelScope.launch {
                conversationId = chatRepo.getOrCreateDirectConversation(currentUid, recipientId)
                loadMessages()
                loadPinnedMessage()
            }
        }
        viewModelScope.launch {
            val me = userRepo.getUser(currentUid)
            myName  = me?.name     ?: ""
            myPhoto = me?.photoUrl ?: ""
        }
    }

    private fun loadMessages() = viewModelScope.launch {
        chatRepo.getMessages(conversationId).collect { msgs ->
            _uiState.update { it.copy(messages = msgs) }
        }
    }

    private fun loadPinnedMessage() = viewModelScope.launch {
        val pinned = chatRepo.getPinnedMessage(conversationId)
        _uiState.update { it.copy(pinnedMessage = pinned) }
    }

    fun sendText(content: String) {
        if (content.isBlank() || conversationId.isBlank()) return
        viewModelScope.launch {
            chatRepo.sendMessage(conversationId, currentUid, myName, myPhoto, content)
        }
    }

    fun sendLocation(lat: Double, lng: Double) = viewModelScope.launch {
        chatRepo.sendMessage(
            conversationId, currentUid, myName, myPhoto,
            content   = "📍 ${String.format("%.5f", lat)}, ${String.format("%.5f", lng)}",
            type      = MessageType.LOCATION,
            latitude  = lat,
            longitude = lng
        )
    }

    // Sensor de microfone: grava normalmente mas descarta o arquivo (sem Storage)
    fun startRecording() {
        try {
            audioRecorder.start()
            _uiState.update { it.copy(isRecording = true) }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = "Erro ao iniciar gravação: ${e.localizedMessage}") }
        }
    }

    fun stopRecording() {
        val file = audioRecorder.stop()
        file?.delete()
        _uiState.update {
            it.copy(
                isRecording = false,
                infoMessage = "Áudio gravado! (envio desabilitado — plano gratuito Firebase)"
            )
        }
    }

    fun cancelRecording() {
        audioRecorder.stop()
        _uiState.update { it.copy(isRecording = false) }
    }

    // Sensor de câmera: foto tirada mas não enviada (sem Storage)
    fun onCameraPhotoTaken() {
        _uiState.update {
            it.copy(infoMessage = "Foto capturada! (envio desabilitado — plano gratuito Firebase)")
        }
    }

    fun pinMessage(message: Message) = viewModelScope.launch {
        chatRepo.pinMessage(conversationId, message.id)
        _uiState.update { it.copy(pinnedMessage = message) }
    }

    fun unpinMessage() = viewModelScope.launch {
        val pinId = _uiState.value.pinnedMessage?.id ?: return@launch
        chatRepo.unpinMessage(conversationId, pinId)
        _uiState.update { it.copy(pinnedMessage = null) }
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }

    fun markAsRead(messageId: String) = viewModelScope.launch {
        chatRepo.markAsRead(conversationId, messageId)
    }

    fun clearError()       { _uiState.update { it.copy(error = null) } }
    fun clearInfoMessage() { _uiState.update { it.copy(infoMessage = null) } }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.release()
    }
}
