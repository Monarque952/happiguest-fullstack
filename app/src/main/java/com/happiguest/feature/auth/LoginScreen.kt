package com.happiguest.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.BrandWordmark
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.HappiGuestBrand
import com.happiguest.core.designsystem.theme.HappiGuestBrandSoft
import com.happiguest.core.designsystem.theme.HappiGuestInk
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface

@Composable
fun LoginScreen(viewModel: AuthViewModel, onLoginSuccess: () -> Unit, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var username by rememberSaveable { mutableStateOf("") }
    // Keep the secret out of saved instance state.
    var password by remember { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val compactLayout = LocalConfiguration.current.screenHeightDp < 600
    val submit = {
        if (!uiState.isLoading) {
            focusManager.clearFocus()
            viewModel.login(username, password, onLoginSuccess)
        }
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HappiGuestBrand,
        unfocusedBorderColor = BorderSubtle,
        focusedContainerColor = IvorySurface,
        unfocusedContainerColor = IvorySurface,
    )
    // A single scroll surface keeps the form reachable on short screens and while the keyboard is open.
    Column(
        modifier.fillMaxSize()
            .background(IvoryBackground)
            .verticalScroll(rememberScrollState())
    ) {
        if (compactLayout) {
            BrandWordmark(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp))
        } else {
            Column(
                Modifier.fillMaxWidth()
                    .background(HappiGuestInk)
                    .padding(horizontal = 24.dp, vertical = 32.dp),
            ) {
                BrandWordmark(inverted = true)
                Spacer(Modifier.height(36.dp))
                Text("ESPACE OPÉRATEUR", style = MaterialTheme.typography.labelMedium, color = HappiGuestBrandSoft)
                Spacer(Modifier.height(16.dp))
                Text("Un accueil sans compromis.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = IvorySurface)
                Spacer(Modifier.height(12.dp))
                Text("Gérez chaque entrée avec clarté et précision.", style = MaterialTheme.typography.bodyMedium, color = HappiGuestBrandSoft)
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(
                    IvoryBackground,
                    if (compactLayout) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                )
                .padding(horizontal = 24.dp, vertical = if (compactLayout) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Se connecter", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = HappiGuestInk)
            Text("Accédez à votre espace événementiel", style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = username, onValueChange = { username = it },
                label = { Text("Identifiant") }, placeholder = { Text("Votre identifiant") },
                modifier = Modifier.fillMaxWidth().testTag("input_username"), enabled = !uiState.isLoading,
                singleLine = true, leadingIcon = { Icon(Icons.Default.Person, null, tint = CharcoalMuted) },
                colors = fieldColors, shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Mot de passe ou code PIN") },
                modifier = Modifier.fillMaxWidth().testTag("input_password"), enabled = !uiState.isLoading,
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = CharcoalMuted) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            if (passwordVisible) "Masquer le mot de passe" else "Afficher le mot de passe")
                    }
                },
                colors = fieldColors, shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
            )
            uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            PrimaryButton(text = "Se connecter", onClick = submit, icon = Icons.AutoMirrored.Filled.Login,
                loading = uiState.isLoading, modifier = Modifier.fillMaxWidth(), testTag = "btn_login_submit")
            Text("Accès réservé aux utilisateurs autorisés", modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
        }
    }
}
