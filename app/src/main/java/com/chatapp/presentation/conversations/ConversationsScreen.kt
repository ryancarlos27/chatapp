package com.chatapp.presentation.conversations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chatapp.data.model.Conversation
import com.chatapp.data.model.MessageType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationsScreen(
    onNavigateToChat: (convId: String, uid: String, isGroup: Boolean) -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToGroup: () -> Unit,
    viewModel: ConversationsViewModel = hiltViewModel()
) {
    val conversations by viewModel.filtered.collectAsStateWithLifecycle()
    val searchQuery   by viewModel.searchQuery.collectAsStateWithLifecycle()
    var searching     by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (searching) {
                SearchBar(
                    query          = searchQuery,
                    onQueryChange  = viewModel::setSearchQuery,
                    onSearch       = {},
                    active         = false,
                    onActiveChange = {},
                    placeholder    = { Text("Buscar conversa…") },
                    leadingIcon    = {
                        IconButton(onClick = { searching = false; viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.ArrowBack, null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {}
            } else {
                TopAppBar(
                    title  = { Text("ChatApp", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { searching = true }) {
                            Icon(Icons.Default.Search, "Buscar")
                        }
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.Person, "Perfil")
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            Column {
                SmallFloatingActionButton(
                    onClick = onNavigateToGroup,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) { Icon(Icons.Default.Group, "Novo grupo") }
                Spacer(Modifier.height(8.dp))
                FloatingActionButton(onClick = onNavigateToContacts) {
                    Icon(Icons.Default.Edit, "Nova conversa")
                }
            }
        }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ChatBubbleOutline, null, Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("Nenhuma conversa ainda",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Toque no ✏️ para começar",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(conversations, key = { it.id }) { conv ->
                    ConversationItem(
                        conversation = conv,
                        myUid        = viewModel.currentUid,
                        onClick      = {
                            val uid = if (conv.isGroup) "" else conv.otherUser?.uid ?: ""
                            onNavigateToChat(conv.id, uid, conv.isGroup)
                        }
                    )
                    HorizontalDivider(Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}

@Composable
private fun ConversationItem(
    conversation: Conversation,
    myUid: String,
    onClick: () -> Unit
) {
    val name    = if (conversation.isGroup) conversation.groupName
                  else conversation.otherUser?.name ?: "Usuário"
    val photo   = if (conversation.isGroup) conversation.groupPhotoUrl
                  else conversation.otherUser?.photoUrl ?: ""
    val preview = buildPreview(conversation)
    val time    = formatTime(conversation.lastMessageTime)
    val online  = conversation.otherUser?.status == "online"

    ListItem(
        modifier     = Modifier.clickable(onClick = onClick),
        headlineContent  = { Text(name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Text(preview, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
        },
        trailingContent  = {
            Column(horizontalAlignment = Alignment.End) {
                if (time.isNotEmpty()) Text(time, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (conversation.unreadCount > 0) {
                    Spacer(Modifier.height(4.dp))
                    Badge { Text(conversation.unreadCount.toString()) }
                }
            }
        },
        leadingContent   = {
            Box {
                if (photo.isNotEmpty()) {
                    AsyncImage(model = photo, contentDescription = null,
                        modifier = Modifier.size(52.dp).clip(CircleShape))
                } else {
                    Surface(Modifier.size(52.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primaryContainer) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(name.take(1).uppercase(), fontWeight = FontWeight.Bold,
                                fontSize = 20.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                if (!conversation.isGroup && online) {
                    Surface(Modifier.size(14.dp).align(Alignment.BottomEnd).clip(CircleShape),
                        color = MaterialTheme.colorScheme.tertiary) {}
                }
            }
        }
    )
}

private fun buildPreview(c: Conversation): String = when (c.lastMessageType) {
    MessageType.IMAGE    -> "📷 Foto"
    MessageType.AUDIO    -> "🎵 Áudio"
    MessageType.VIDEO    -> "🎬 Vídeo"
    MessageType.FILE     -> "📎 Arquivo"
    MessageType.LOCATION -> "📍 Localização"
    else                 -> c.lastMessage.ifEmpty { "Nenhuma mensagem" }
}

private fun formatTime(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val cal  = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when {
        cal.get(Calendar.DATE) == then.get(Calendar.DATE) ->
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        cal.get(Calendar.WEEK_OF_YEAR) == then.get(Calendar.WEEK_OF_YEAR) ->
            SimpleDateFormat("EEE", Locale("pt", "BR")).format(Date(timestamp))
        else ->
            SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
    }
}
