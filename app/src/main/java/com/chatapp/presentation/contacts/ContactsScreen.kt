package com.chatapp.presentation.contacts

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chatapp.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    onStartChat: (uid: String) -> Unit,
    onBack: () -> Unit,
    viewModel: ContactsViewModel = hiltViewModel()
) {
    val contacts    by viewModel.filtered.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val context     = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                },
                title   = { Text("Contatos") },
                actions = {
                    IconButton(onClick = {
                        viewModel.importDeviceContacts(context.contentResolver)
                    }) {
                        Icon(Icons.Default.Contacts, "Importar contatos")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value         = searchQuery,
                onValueChange = viewModel::setQuery,
                placeholder   = { Text("Buscar por nome ou e-mail…") },
                leadingIcon   = { Icon(Icons.Default.Search, null) },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth().padding(12.dp)
            )
            LazyColumn {
                items(contacts, key = { it.uid }) { user ->
                    ContactItem(user = user, onClick = { onStartChat(user.uid) })
                    HorizontalDivider(Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}

@Composable
private fun ContactItem(user: User, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent  = { Text(user.name, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text(user.email, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingContent  = {
            Text(
                text  = if (user.status == "online") "online" else "offline",
                style = MaterialTheme.typography.labelSmall,
                color = if (user.status == "online") MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingContent   = {
            if (user.photoUrl.isNotEmpty()) {
                AsyncImage(model = user.photoUrl, contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(CircleShape))
            } else {
                Surface(Modifier.size(48.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(user.name.take(1).uppercase(), fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
    )
}
