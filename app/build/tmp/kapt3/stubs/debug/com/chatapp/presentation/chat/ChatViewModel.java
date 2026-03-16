package com.chatapp.presentation.chat;

import android.content.Context;
import androidx.lifecycle.ViewModel;
import com.chatapp.data.model.Message;
import com.chatapp.data.model.MessageType;
import com.chatapp.data.repository.AuthRepository;
import com.chatapp.data.repository.ChatRepository;
import com.chatapp.data.repository.UserRepository;
import com.chatapp.util.AudioRecorder;
import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;
import kotlinx.coroutines.flow.*;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0006\n\u0002\b\t\b\u0007\u0018\u00002\u00020\u0001B)\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0001\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ\u0006\u0010\"\u001a\u00020#J\u0006\u0010$\u001a\u00020#J\u0006\u0010%\u001a\u00020#J\u001e\u0010&\u001a\u00020#2\u0006\u0010\'\u001a\u00020\r2\u0006\u0010(\u001a\u00020\r2\u0006\u0010)\u001a\u00020*J\b\u0010+\u001a\u00020,H\u0002J\b\u0010-\u001a\u00020,H\u0002J\u000e\u0010.\u001a\u00020,2\u0006\u0010/\u001a\u00020\rJ\u0006\u00100\u001a\u00020#J\b\u00101\u001a\u00020#H\u0014J\u000e\u00102\u001a\u00020,2\u0006\u00103\u001a\u00020\u0019J\u0016\u00104\u001a\u00020,2\u0006\u00105\u001a\u0002062\u0006\u00107\u001a\u000206J\u000e\u00108\u001a\u00020#2\u0006\u00109\u001a\u00020\rJ\u000e\u0010:\u001a\u00020#2\u0006\u0010;\u001a\u00020\rJ\u0006\u0010<\u001a\u00020#J\u0006\u0010=\u001a\u00020#J\u0006\u0010>\u001a\u00020,R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u0013\u001a\u00020\r8F\u00a2\u0006\u0006\u001a\u0004\b\u0014\u0010\u0015R\u001d\u0010\u0016\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00190\u00180\u0017\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u000e\u0010\u001c\u001a\u00020\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\r0\u0017\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u001bR\u0017\u0010 \u001a\b\u0012\u0004\u0012\u00020\u000f0\u0017\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001bR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006?"}, d2 = {"Lcom/chatapp/presentation/chat/ChatViewModel;", "Landroidx/lifecycle/ViewModel;", "chatRepo", "Lcom/chatapp/data/repository/ChatRepository;", "userRepo", "Lcom/chatapp/data/repository/UserRepository;", "authRepo", "Lcom/chatapp/data/repository/AuthRepository;", "context", "Landroid/content/Context;", "(Lcom/chatapp/data/repository/ChatRepository;Lcom/chatapp/data/repository/UserRepository;Lcom/chatapp/data/repository/AuthRepository;Landroid/content/Context;)V", "_searchQuery", "Lkotlinx/coroutines/flow/MutableStateFlow;", "", "_uiState", "Lcom/chatapp/presentation/chat/ChatUiState;", "audioRecorder", "Lcom/chatapp/util/AudioRecorder;", "conversationId", "currentUid", "getCurrentUid", "()Ljava/lang/String;", "filteredMessages", "Lkotlinx/coroutines/flow/StateFlow;", "", "Lcom/chatapp/data/model/Message;", "getFilteredMessages", "()Lkotlinx/coroutines/flow/StateFlow;", "myName", "myPhoto", "searchQuery", "getSearchQuery", "uiState", "getUiState", "cancelRecording", "", "clearError", "clearInfoMessage", "init", "convId", "recipientId", "isGroup", "", "loadMessages", "Lkotlinx/coroutines/Job;", "loadPinnedMessage", "markAsRead", "messageId", "onCameraPhotoTaken", "onCleared", "pinMessage", "message", "sendLocation", "lat", "", "lng", "sendText", "content", "setSearchQuery", "q", "startRecording", "stopRecording", "unpinMessage", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class ChatViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.chatapp.data.repository.ChatRepository chatRepo = null;
    @org.jetbrains.annotations.NotNull()
    private final com.chatapp.data.repository.UserRepository userRepo = null;
    @org.jetbrains.annotations.NotNull()
    private final com.chatapp.data.repository.AuthRepository authRepo = null;
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.chatapp.presentation.chat.ChatUiState> _uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.chatapp.presentation.chat.ChatUiState> uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.String> _searchQuery = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.String> searchQuery = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.chatapp.data.model.Message>> filteredMessages = null;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String conversationId = "";
    @org.jetbrains.annotations.NotNull()
    private java.lang.String myName = "";
    @org.jetbrains.annotations.NotNull()
    private java.lang.String myPhoto = "";
    @org.jetbrains.annotations.NotNull()
    private final com.chatapp.util.AudioRecorder audioRecorder = null;
    
    @javax.inject.Inject()
    public ChatViewModel(@org.jetbrains.annotations.NotNull()
    com.chatapp.data.repository.ChatRepository chatRepo, @org.jetbrains.annotations.NotNull()
    com.chatapp.data.repository.UserRepository userRepo, @org.jetbrains.annotations.NotNull()
    com.chatapp.data.repository.AuthRepository authRepo, @dagger.hilt.android.qualifiers.ApplicationContext()
    @org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getCurrentUid() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.chatapp.presentation.chat.ChatUiState> getUiState() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.String> getSearchQuery() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.chatapp.data.model.Message>> getFilteredMessages() {
        return null;
    }
    
    public final void init(@org.jetbrains.annotations.NotNull()
    java.lang.String convId, @org.jetbrains.annotations.NotNull()
    java.lang.String recipientId, boolean isGroup) {
    }
    
    private final kotlinx.coroutines.Job loadMessages() {
        return null;
    }
    
    private final kotlinx.coroutines.Job loadPinnedMessage() {
        return null;
    }
    
    public final void sendText(@org.jetbrains.annotations.NotNull()
    java.lang.String content) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job sendLocation(double lat, double lng) {
        return null;
    }
    
    public final void startRecording() {
    }
    
    public final void stopRecording() {
    }
    
    public final void cancelRecording() {
    }
    
    public final void onCameraPhotoTaken() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job pinMessage(@org.jetbrains.annotations.NotNull()
    com.chatapp.data.model.Message message) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job unpinMessage() {
        return null;
    }
    
    public final void setSearchQuery(@org.jetbrains.annotations.NotNull()
    java.lang.String q) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job markAsRead(@org.jetbrains.annotations.NotNull()
    java.lang.String messageId) {
        return null;
    }
    
    public final void clearError() {
    }
    
    public final void clearInfoMessage() {
    }
    
    @java.lang.Override()
    protected void onCleared() {
    }
}