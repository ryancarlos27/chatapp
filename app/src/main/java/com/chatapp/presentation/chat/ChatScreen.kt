package com.chatapp.presentation.chat

import android.Manifest
import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chatapp.data.model.Message
import com.chatapp.data.model.MessageStatus
import com.chatapp.data.model.MessageType
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class, ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    conversationId: String,
    recipientId: String,
    isGroup: Boolean,
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val context       = LocalContext.current
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery   by viewModel.searchQuery.collectAsStateWithLifecycle()
    val displayedMsgs by viewModel.filteredMessages.collectAsStateWithLifecycle()
    val listState     = rememberLazyListState()

    var inputText  by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var cameraUri  by remember { mutableStateOf<Uri?>(null) }

    val permissions = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    LaunchedEffect(conversationId, recipientId) {
        viewModel.init(conversationId, recipientId, isGroup)
        permissions.launchMultiplePermissionRequest()
    }

    LaunchedEffect(displayedMsgs.size) {
        if (displayedMsgs.isNotEmpty())
            listState.animateScrollToItem(displayedMsgs.size - 1)
    }

    // Câmera — sensor demonstrado; foto não é enviada (sem Storage)
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) viewModel.onCameraPhotoTaken()
        cameraUri?.let { uri ->
            try { context.contentResolver.delete(uri, null, null) } catch (_: Exception) {}
        }
    }

    fun launchCamera() {
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "img_${System.currentTimeMillis()}.jpg"
        )
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        cameraUri = uri
        cameraLauncher.launch(uri)
    }

    // Snackbar host para infoMessage e error
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearInfoMessage()
        }
    }
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                    },
                    title = {
                        Text(
                            if (isGroup) "Grupo" else "Chat",
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        // Câmera (sensor — Req #15)
                        IconButton(onClick = {
                            if (permissions.allPermissionsGranted) launchCamera()
                            else permissions.launchMultiplePermissionRequest()
                        }) { Icon(Icons.Default.CameraAlt, "Câmera") }
                        // Busca (Req #14)
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(Icons.Default.Search, "Buscar mensagens")
                        }
                    }
                )
                // Barra de busca por palavra-chave (Req #14)
                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value         = searchQuery,
                        onValueChange = viewModel::setSearchQuery,
                        placeholder   = { Text("Buscar mensagens…") },
                        leadingIcon   = { Icon(Icons.Default.Search, null) },
                        trailingIcon  = {
                            if (searchQuery.isNotEmpty())
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, null)
                                }
                        },
                        singleLine = true,
                        modifier   = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                // Banner de mensagem fixada (Req #13)
                uiState.pinnedMessage?.let { pinned ->
                    PinnedMessageBanner(message = pinned, onUnpin = viewModel::unpinMessage)
                }
            }
        },
        bottomBar = {
            ChatInputBar(
                text           = inputText,
                onTextChange   = { inputText = it },
                isRecording    = uiState.isRecording,
                onSendText     = { viewModel.sendText(inputText); inputText = "" },
                onStartRecord  = {
                    if (permissions.allPermissionsGranted) viewModel.startRecording()
                    else permissions.launchMultiplePermissionRequest()
                },
                onStopRecord   = { viewModel.stopRecording() },
                onCancelRecord = { viewModel.cancelRecording() }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state               = listState,
                modifier            = Modifier.fillMaxSize(),
                contentPadding      = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val grouped = displayedMsgs.groupBy { formatDate(it.timestamp) }
                grouped.forEach { (date, msgs) ->
                    item { DateDivider(date) }
                    items(msgs, key = { it.id }) { msg ->
                        MessageBubble(
                            message     = msg,
                            isMe        = msg.senderId == viewModel.currentUid,
                            searchQuery = searchQuery,
                            onPin       = { viewModel.pinMessage(msg) }
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
            }

            // Botão de localização GPS (sensor — Req #15)
            SmallFloatingActionButton(
                onClick = {
                    if (permissions.allPermissionsGranted)
                        sendCurrentLocation(context, viewModel)
                    else permissions.launchMultiplePermissionRequest()
                },
                modifier       = Modifier.align(Alignment.BottomEnd).padding(end = 72.dp, bottom = 8.dp),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Icon(Icons.Default.LocationOn, "Enviar localização", Modifier.size(20.dp))
            }
        }
    }
}

// ── Pinned Message Banner (Req #13) ───────────────────────────────────────────

@Composable
private fun PinnedMessageBanner(message: Message, onUnpin: () -> Unit) {
    Surface(
        color    = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.PushPin, null, Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text("Mensagem fixada", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text(message.content, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onUnpin, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Close, "Desafixar", Modifier.size(16.dp))
            }
        }
    }
}

// ── Message Bubble ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: Message,
    isMe: Boolean,
    searchQuery: String,
    onPin: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier            = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        if (!isMe) {
            Text(message.senderName, style = MaterialTheme.typography.labelSmall,
                color    = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp))
        }

        Box {
            Surface(
                shape = RoundedCornerShape(
                    topStart    = if (isMe) 16.dp else 4.dp,
                    topEnd      = if (isMe) 4.dp else 16.dp,
                    bottomStart = 16.dp, bottomEnd = 16.dp
                ),
                color    = if (isMe) MaterialTheme.colorScheme.primaryContainer
                           else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .combinedClickable(onClick = {}, onLongClick = { showMenu = true })
            ) {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    when (message.type) {
                        MessageType.IMAGE    -> ImageMessage(message.mediaUrl.ifEmpty { message.content })
                        MessageType.LOCATION -> LocationMessage(message.latitude, message.longitude)
                        else                 -> HighlightedText(message.content, searchQuery)
                    }
                    Row(
                        Modifier.align(Alignment.End).padding(top = 2.dp),
                        verticalAlignment    = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                        if (isMe) StatusIcon(message.status)
                        if (message.isPinned) Icon(Icons.Default.PushPin, null, Modifier.size(10.dp),
                            tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(
                    text        = { Text("Fixar mensagem") },
                    onClick     = { onPin(); showMenu = false },
                    leadingIcon = { Icon(Icons.Default.PushPin, null) }
                )
            }
        }
    }
}

// ── Conteúdo das bolhas ────────────────────────────────────────────────────────

@Composable
private fun HighlightedText(text: String, query: String) {
    if (query.isBlank()) { Text(text); return }
    val annotated = buildAnnotatedString {
        var start = 0
        val lower = text.lowercase()
        val lq    = query.lowercase()
        while (true) {
            val idx = lower.indexOf(lq, start)
            if (idx < 0) { append(text.substring(start)); break }
            append(text.substring(start, idx))
            withStyle(SpanStyle(background = Color.Yellow, fontWeight = FontWeight.Bold)) {
                append(text.substring(idx, idx + query.length))
            }
            start = idx + query.length
        }
    }
    Text(annotated)
}

@Composable
private fun ImageMessage(url: String) {
    AsyncImage(model = url, contentDescription = "Imagem",
        modifier = Modifier.size(200.dp).clip(RoundedCornerShape(8.dp)))
}

@Composable
private fun LocationMessage(lat: Double, lng: Double) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.width(4.dp))
        Column {
            Text("Localização compartilhada", fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodySmall)
            Text("%.5f, %.5f".format(lat, lng), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StatusIcon(status: String) {
    val icon = when (status) {
        MessageStatus.DELIVERED, MessageStatus.READ -> Icons.Default.DoneAll
        else                                        -> Icons.Default.Done
    }
    val tint = if (status == MessageStatus.READ) MaterialTheme.colorScheme.primary
               else MaterialTheme.colorScheme.onSurfaceVariant
    Icon(icon, null, Modifier.size(12.dp), tint = tint)
}

// ── Divisor de data ────────────────────────────────────────────────────────────

@Composable
private fun DateDivider(date: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        HorizontalDivider()
        Surface(shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(date, modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall)
        }
    }
}

// ── Barra de input ─────────────────────────────────────────────────────────────

@Composable
private fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    isRecording: Boolean,
    onSendText: () -> Unit,
    onStartRecord: () -> Unit,
    onStopRecord: () -> Unit,
    onCancelRecord: () -> Unit
) {
    Surface(shadowElevation = 4.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (isRecording) {
                RecordingIndicator(onStop = onStopRecord, onCancel = onCancelRecord)
            } else {
                OutlinedTextField(
                    value         = text,
                    onValueChange = onTextChange,
                    placeholder   = { Text("Mensagem…") },
                    modifier      = Modifier.weight(1f),
                    maxLines      = 4,
                    shape         = RoundedCornerShape(24.dp)
                )
                Spacer(Modifier.width(4.dp))
                if (text.isBlank()) {
                    // Botão de microfone (sensor — Req #15)
                    IconButton(onClick = onStartRecord) {
                        Icon(Icons.Default.Mic, "Gravar áudio")
                    }
                } else {
                    IconButton(
                        onClick = onSendText,
                        colors  = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor   = MaterialTheme.colorScheme.onPrimary
                        )
                    ) { Icon(Icons.Default.Send, "Enviar") }
                }
            }
        }
    }
}

@Composable
private fun RecordingIndicator(onStop: () -> Unit, onCancel: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onCancel) {
            Icon(Icons.Default.Delete, "Cancelar", tint = MaterialTheme.colorScheme.error)
        }
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {
            Surface(Modifier.size(10.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.error) {}
            Spacer(Modifier.width(6.dp))
            Text("Gravando…", color = MaterialTheme.colorScheme.error)
        }
        IconButton(
            onClick = onStop,
            colors  = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor   = MaterialTheme.colorScheme.onPrimary
            )
        ) { Icon(Icons.Default.Stop, "Parar gravação") }
    }
}

// ── Helpers ────────────────────────────────────────────────────────────────────

private fun formatDate(ts: Long): String {
    val today  = Calendar.getInstance()
    val msgCal = Calendar.getInstance().apply { timeInMillis = ts }
    return when {
        today.get(Calendar.DATE) == msgCal.get(Calendar.DATE) &&
        today.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR)     -> "Hoje"
        today.get(Calendar.DATE) - 1 == msgCal.get(Calendar.DATE) &&
        today.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR)     -> "Ontem"
        else -> SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date(ts))
    }
}

private fun sendCurrentLocation(context: Context, viewModel: ChatViewModel) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    try {
        client.lastLocation.addOnSuccessListener { location ->
            location?.let { viewModel.sendLocation(it.latitude, it.longitude) }
        }
    } catch (_: SecurityException) {}
}
