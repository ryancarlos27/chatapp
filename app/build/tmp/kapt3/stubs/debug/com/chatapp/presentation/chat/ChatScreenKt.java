package com.chatapp.presentation.chat;

import android.Manifest;
import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Environment;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.compose.foundation.layout.*;
import androidx.compose.material.icons.Icons;
import androidx.compose.material.icons.filled.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.core.content.FileProvider;
import com.chatapp.data.model.Message;
import com.chatapp.data.model.MessageStatus;
import com.chatapp.data.model.MessageType;
import com.google.accompanist.permissions.ExperimentalPermissionsApi;
import com.google.android.gms.location.LocationServices;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import androidx.compose.foundation.ExperimentalFoundationApi;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000H\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001ad\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00010\u00052\u0006\u0010\u0006\u001a\u00020\u00072\f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00010\t2\f\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00010\t2\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00010\t2\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00010\tH\u0003\u001a8\u0010\r\u001a\u00020\u00012\u0006\u0010\u000e\u001a\u00020\u00032\u0006\u0010\u000f\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u00072\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00010\t2\b\b\u0002\u0010\u0012\u001a\u00020\u0013H\u0007\u001a\u0010\u0010\u0014\u001a\u00020\u00012\u0006\u0010\u0015\u001a\u00020\u0003H\u0003\u001a\u0018\u0010\u0016\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0017\u001a\u00020\u0003H\u0003\u001a\u0010\u0010\u0018\u001a\u00020\u00012\u0006\u0010\u0019\u001a\u00020\u0003H\u0003\u001a\u0018\u0010\u001a\u001a\u00020\u00012\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001cH\u0003\u001a.\u0010\u001e\u001a\u00020\u00012\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00072\u0006\u0010\"\u001a\u00020\u00032\f\u0010#\u001a\b\u0012\u0004\u0012\u00020\u00010\tH\u0003\u001a\u001e\u0010$\u001a\u00020\u00012\u0006\u0010\u001f\u001a\u00020 2\f\u0010%\u001a\b\u0012\u0004\u0012\u00020\u00010\tH\u0003\u001a$\u0010&\u001a\u00020\u00012\f\u0010\'\u001a\b\u0012\u0004\u0012\u00020\u00010\t2\f\u0010(\u001a\b\u0012\u0004\u0012\u00020\u00010\tH\u0003\u001a\u0010\u0010)\u001a\u00020\u00012\u0006\u0010*\u001a\u00020\u0003H\u0003\u001a\u0010\u0010+\u001a\u00020\u00032\u0006\u0010,\u001a\u00020-H\u0002\u001a\u0018\u0010.\u001a\u00020\u00012\u0006\u0010/\u001a\u0002002\u0006\u0010\u0012\u001a\u00020\u0013H\u0002\u00a8\u00061"}, d2 = {"ChatInputBar", "", "text", "", "onTextChange", "Lkotlin/Function1;", "isRecording", "", "onSendText", "Lkotlin/Function0;", "onStartRecord", "onStopRecord", "onCancelRecord", "ChatScreen", "conversationId", "recipientId", "isGroup", "onBack", "viewModel", "Lcom/chatapp/presentation/chat/ChatViewModel;", "DateDivider", "date", "HighlightedText", "query", "ImageMessage", "url", "LocationMessage", "lat", "", "lng", "MessageBubble", "message", "Lcom/chatapp/data/model/Message;", "isMe", "searchQuery", "onPin", "PinnedMessageBanner", "onUnpin", "RecordingIndicator", "onStop", "onCancel", "StatusIcon", "status", "formatDate", "ts", "", "sendCurrentLocation", "context", "Landroid/content/Context;", "app_debug"})
public final class ChatScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class, com.google.accompanist.permissions.ExperimentalPermissionsApi.class, androidx.compose.foundation.ExperimentalFoundationApi.class})
    @androidx.compose.runtime.Composable()
    public static final void ChatScreen(@org.jetbrains.annotations.NotNull()
    java.lang.String conversationId, @org.jetbrains.annotations.NotNull()
    java.lang.String recipientId, boolean isGroup, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBack, @org.jetbrains.annotations.NotNull()
    com.chatapp.presentation.chat.ChatViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void PinnedMessageBanner(com.chatapp.data.model.Message message, kotlin.jvm.functions.Function0<kotlin.Unit> onUnpin) {
    }
    
    @kotlin.OptIn(markerClass = {androidx.compose.foundation.ExperimentalFoundationApi.class})
    @androidx.compose.runtime.Composable()
    private static final void MessageBubble(com.chatapp.data.model.Message message, boolean isMe, java.lang.String searchQuery, kotlin.jvm.functions.Function0<kotlin.Unit> onPin) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void HighlightedText(java.lang.String text, java.lang.String query) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void ImageMessage(java.lang.String url) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void LocationMessage(double lat, double lng) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void StatusIcon(java.lang.String status) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void DateDivider(java.lang.String date) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void ChatInputBar(java.lang.String text, kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onTextChange, boolean isRecording, kotlin.jvm.functions.Function0<kotlin.Unit> onSendText, kotlin.jvm.functions.Function0<kotlin.Unit> onStartRecord, kotlin.jvm.functions.Function0<kotlin.Unit> onStopRecord, kotlin.jvm.functions.Function0<kotlin.Unit> onCancelRecord) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void RecordingIndicator(kotlin.jvm.functions.Function0<kotlin.Unit> onStop, kotlin.jvm.functions.Function0<kotlin.Unit> onCancel) {
    }
    
    private static final java.lang.String formatDate(long ts) {
        return null;
    }
    
    private static final void sendCurrentLocation(android.content.Context context, com.chatapp.presentation.chat.ChatViewModel viewModel) {
    }
}