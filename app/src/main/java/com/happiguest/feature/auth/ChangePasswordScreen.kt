package com.happiguest.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.IvoryBackground

@Composable
fun ChangePasswordScreen(
    authViewModel: AuthViewModel,
    onChanged: () -> Unit,
    onLogout: () -> Unit,
    mandatory: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val state by authViewModel.uiState.collectAsStateWithLifecycle()
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (mandatory) "Sécuriser le compte" else "Modifier le mot de passe",
                subtitle = if (mandatory) "Changement obligatoire" else "Sécurité du compte",
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FlatContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            if (mandatory) "Votre mot de passe temporaire doit être remplacé avant de continuer."
                            else "Saisissez votre mot de passe actuel, puis choisissez un nouveau mot de passe.",
                            color = CharcoalText,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text("Choisissez un mot de passe d'au moins 10 caractères. Il ne sera jamais affiché dans les journaux.", color = CharcoalMuted)
                        PasswordField("Mot de passe temporaire", currentPassword) { currentPassword = it }
                        PasswordField("Nouveau mot de passe", newPassword) { newPassword = it }
                        PasswordField("Confirmer le nouveau mot de passe", confirmation) { confirmation = it }
                        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        PrimaryButton(
                            text = "Enregistrer le nouveau mot de passe",
                            onClick = { authViewModel.changePassword(currentPassword, newPassword, onChanged) },
                            icon = Icons.Default.Lock,
                            enabled = currentPassword.isNotBlank() && newPassword.length >= 10 && newPassword == confirmation && !state.isLoading,
                            loading = state.isLoading,
                            testTag = "change_password_button",
                        )
                    }
                }
            }
            item {
                DangerButton(text = "Se déconnecter", onClick = onLogout, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun PasswordField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
