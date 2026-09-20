package com.happiguest.feature.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.data.remote.CreateUserInput
import com.happiguest.data.remote.ManagedUser
import com.happiguest.data.remote.UserRoleDto

@Composable
fun UserManagementScreen(
    viewModel: UserManagementViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRoleDto.AGENT) }
    var roleMenuExpanded by remember { mutableStateOf(false) }
    var resetTarget by remember { mutableStateOf<ManagedUser?>(null) }
    var resetPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Utilisateurs",
                subtitle = "Création et accès opérateurs",
                onBackClick = onBackClick,
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FlatContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Créer un utilisateur", style = MaterialTheme.typography.titleMedium, color = CharcoalText)
                        TextField(username, { username = it }, label = { Text("Identifiant") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        TextField(displayName, { displayName = it }, label = { Text("Nom affiché") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        TextField(password, { password = it }, label = { Text("Mot de passe initial") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { roleMenuExpanded = true }, modifier = Modifier.weight(1f)) {
                                Text(roleLabel(role))
                            }
                            DropdownMenu(expanded = roleMenuExpanded, onDismissRequest = { roleMenuExpanded = false }) {
                                UserRoleDto.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(roleLabel(option)) },
                                        onClick = { role = option; roleMenuExpanded = false },
                                    )
                                }
                            }
                            PrimaryButton(
                                text = "Créer",
                                onClick = {
                                    viewModel.create(CreateUserInput(username.trim(), displayName.trim(), password, role))
                                    username = ""
                                    displayName = ""
                                    password = ""
                                },
                                icon = Icons.Default.Add,
                                enabled = username.isNotBlank() && displayName.isNotBlank() && password.length >= 10 && !state.isSaving,
                                loading = state.isSaving,
                                modifier = Modifier.weight(1f),
                                testTag = "create_user_button",
                            )
                        }
                        state.error?.let { Text(it, color = StatusBlockedRed, style = MaterialTheme.typography.bodySmall) }
                        state.message?.let { Text(it, color = StatusActiveGreen, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
            item { Text("Comptes existants", style = MaterialTheme.typography.titleMedium, color = CharcoalText) }
            items(state.users, key = { it.id }) { user ->
                UserRow(
                    user = user,
                    onToggle = { viewModel.setActive(user.id, !user.active) },
                    onResetPassword = { resetTarget = user; resetPassword = "" },
                )
            }
        }
    }

    resetTarget?.let { user ->
        AlertDialog(
            onDismissRequest = { resetTarget = null },
            title = { Text("Réinitialiser le mot de passe") },
            text = {
                TextField(
                    value = resetPassword,
                    onValueChange = { resetPassword = it },
                    label = { Text("Nouveau mot de passe") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.resetPassword(user.id, resetPassword); resetTarget = null },
                    enabled = resetPassword.length >= 10,
                ) { Text("Réinitialiser") }
            },
            dismissButton = { TextButton(onClick = { resetTarget = null }) { Text("Annuler") } },
        )
    }
}

@Composable
private fun UserRow(user: ManagedUser, onToggle: () -> Unit, onResetPassword: () -> Unit) {
    FlatContainer {
        Column {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.displayName, style = MaterialTheme.typography.titleSmall, color = CharcoalText)
                    Text("@${user.username} · ${roleLabel(user.role)}", style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
                    Text(if (user.active) "Actif" else "Désactivé", color = if (user.active) StatusActiveGreen else StatusBlockedRed)
                }
                IconButton(onClick = onToggle) {
                    Icon(if (user.active) Icons.Default.RemoveCircleOutline else Icons.Default.Check, contentDescription = if (user.active) "Désactiver" else "Activer")
                }
                IconButton(onClick = onResetPassword) {
                    Icon(Icons.Default.Lock, contentDescription = "Réinitialiser le mot de passe")
                }
            }
        }
    }
}

private fun roleLabel(role: UserRoleDto): String = when (role) {
    UserRoleDto.ADMIN -> "Administrateur"
    UserRoleDto.SUPERVISOR -> "Superviseur"
    UserRoleDto.AGENT -> "Agent"
}
