package com.chatapp.presentation.navigation;

import androidx.compose.runtime.Composable;
import androidx.lifecycle.compose.collectAsStateWithLifecycle;
import androidx.navigation.NavType;
import com.chatapp.presentation.auth.AuthViewModel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\u000b\n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u001e\u0010\u000b\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\u00042\u0006\u0010\r\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\u000fR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2 = {"Lcom/chatapp/presentation/navigation/Route;", "", "()V", "CHAT", "", "CONTACTS", "CONVERSATIONS", "CREATE_GROUP", "LOGIN", "PROFILE", "REGISTER", "chat", "convId", "recipientId", "isGroup", "", "app_debug"})
public final class Route {
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String LOGIN = "login";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String REGISTER = "register";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CONVERSATIONS = "conversations";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CHAT = "chat/{conversationId}/{recipientId}/{isGroup}";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CONTACTS = "contacts";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PROFILE = "profile";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CREATE_GROUP = "createGroup";
    @org.jetbrains.annotations.NotNull()
    public static final com.chatapp.presentation.navigation.Route INSTANCE = null;
    
    private Route() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String chat(@org.jetbrains.annotations.NotNull()
    java.lang.String convId, @org.jetbrains.annotations.NotNull()
    java.lang.String recipientId, boolean isGroup) {
        return null;
    }
}