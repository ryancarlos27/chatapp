package com.chatapp.presentation.groups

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chatapp.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    onGroupCreated: (convId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: GroupViewModel = hiltViewModel()
) {
    val users     by viewModel.allUsers.collectAsStateWithLifecycle()
    val selected  by viewModel.selected.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val convId    by viewModel.createdConvId.collectAsStateWithLifecycle()

    var groupName by remember { mutableStateOf("") }

    LaunchedEffect(convId) { convId?.let { onGroupCreated(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                },
                title   = { Text("Novo Grupo") },
                actions = {
                    TextButton(
                        onClick = { viewModel.createGroup(groupName) },
                        enabled = groupName.isNotBlank() && selected.isNotEmpty() && !isLoading
                    ) { Text("Criar") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Nome do grupo
            OutlinedTextField(
                value         = groupName,
                onValueChange = { groupName = it },
                label         = { Text("Nome do grupo") },
                leadingIcon   = { Icon(Icons.Default.Group, null) },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth().padding(16.dp)
            )

            if (selected.isNotEmpty()) {
                Text(
                    "Participantes selecionados: ${selected.size}",
                    style    = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            Text(
                "Selecionar membros",
                style    = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn {
                items(users, key = { it.uid }) { user ->
                    UserSelectItem(
                        user       = user,
                        isSelected = selected.contains(user.uid),
                        onToggle   = { viewModel.toggleUser(user.uid) }
                    )
                }
            }

            if (isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
private fun UserSelectItem(user: User, isSelected: Boolean, onToggle: () -> Unit) {
    ListItem(
        modifier          = Modifier.clickable(onClick = onToggle),
        headlineContent   = { Text(user.name, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text(user.email, style = MaterialTheme.typography.bodySmall) },
        trailingContent   = { Checkbox(checked = isSelected, onCheckedChange = { onToggle() }) },
        leadingContent    = {
            Surface(Modifier.size(40.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Text(user.name.take(1).uppercase(), fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    )
}
