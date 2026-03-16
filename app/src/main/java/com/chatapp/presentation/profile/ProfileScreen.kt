package com.chatapp.presentation.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val user      by viewModel.user.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error     by viewModel.error.collectAsStateWithLifecycle()

    var name       by remember { mutableStateOf("") }
    var status     by remember { mutableStateOf("online") }
    var editMode   by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        user?.let { name = it.name; status = it.status }
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title   = { Text("Sair") },
            text    = { Text("Deseja encerrar a sessão?") },
            confirmButton = {
                TextButton(onClick = { viewModel.logout(); onLogout() }) {
                    Text("Sair", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                },
                title   = { Text("Perfil") },
                actions = {
                    if (editMode) {
                        IconButton(onClick = {
                            viewModel.updateProfile(name, status)
                            editMode = false
                        }) { Icon(Icons.Default.Check, "Salvar") }
                    } else {
                        IconButton(onClick = { editMode = true }) {
                            Icon(Icons.Default.Edit, "Editar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Avatar (apenas exibição — sem upload de foto)
            val photoUrl = user?.photoUrl ?: ""
            if (photoUrl.isNotEmpty()) {
                AsyncImage(model = photoUrl, contentDescription = null,
                    modifier = Modifier.size(100.dp).clip(CircleShape))
            } else {
                Surface(Modifier.size(100.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text     = name.take(1).uppercase(),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color    = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            if (editMode) {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    label         = { Text("Nome") },
                    modifier      = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                Text("Status", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("online", "offline", "busy").forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick  = { status = s },
                            label    = { Text(s.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            } else {
                Text(user?.name ?: "", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(user?.email ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                AssistChip(
                    onClick = {},
                    label   = { Text(user?.status?.replaceFirstChar { it.uppercase() } ?: "Online") },
                    leadingIcon = {
                        Icon(Icons.Default.Circle, null, Modifier.size(10.dp),
                            tint = when (user?.status) {
                                "online" -> MaterialTheme.colorScheme.tertiary
                                "busy"   -> MaterialTheme.colorScheme.error
                                else     -> MaterialTheme.colorScheme.onSurfaceVariant
                            })
                    }
                )
            }

            Spacer(Modifier.height(32.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))

            ListItem(
                headlineContent = { Text("Sair", color = MaterialTheme.colorScheme.error) },
                leadingContent  = {
                    Icon(Icons.Default.Logout, null, tint = MaterialTheme.colorScheme.error)
                },
                modifier = Modifier.clickable { showLogout = true }
                    .clip(MaterialTheme.shapes.medium)
            )

            if (isLoading) {
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator()
            }
            error?.let { err ->
                Spacer(Modifier.height(8.dp))
                Text(err, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
