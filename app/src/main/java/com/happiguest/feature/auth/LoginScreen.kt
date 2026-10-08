package com.happiguest.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.DeepOliveLight
import com.happiguest.core.designsystem.theme.HappiGuestInk
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt

@Composable
fun LoginScreen(viewModel: AuthViewModel, onLoginSuccess: () -> Unit, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize().background(HappiGuestInk).imePadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxWidth().weight(0.40f).padding(horizontal = 24.dp, vertical = 24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(DeepOlive), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = IvoryBackground, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("HappiGuest", color = IvoryBackground, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                }
                Spacer(Modifier.size(40.dp))
                Text("ESPACE OPÉRATEUR", color = DeepOliveLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.size(14.dp))
                Text("Un accueil sans compromis.", color = IvoryBackground, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.size(10.dp))
                Text("Gérez chaque entrée avec clarté et précision.", color = IvorySurfaceAlt, fontSize = 12.sp)
            }
            Column(modifier = Modifier.fillMaxWidth().weight(0.60f).clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).background(IvoryBackground).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp)) {
                Text("Se connecter", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = CharcoalText)
                Spacer(Modifier.size(7.dp))
                Text("Accédez à votre espace événementiel", style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
                Spacer(Modifier.size(26.dp))
                Text("IDENTIFIANT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = CharcoalText)
                Spacer(Modifier.size(8.dp))
                OutlinedTextField(value = username, onValueChange = { username = it }, placeholder = { Text("Votre identifiant") }, modifier = Modifier.fillMaxWidth().testTag("input_username"), singleLine = true, leadingIcon = { Icon(Icons.Default.Person, null, tint = CharcoalMuted) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepOlive, unfocusedBorderColor = BorderStrong, focusedContainerColor = IvorySurface, unfocusedContainerColor = IvorySurface), shape = RoundedCornerShape(13.dp))
                Spacer(Modifier.size(22.dp))
                Text("MOT DE PASSE OU CODE PIN", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = CharcoalText)
                Spacer(Modifier.size(8.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, placeholder = { Text("••••••••") }, modifier = Modifier.fillMaxWidth().testTag("input_password"), singleLine = true, visualTransformation = PasswordVisualTransformation(), leadingIcon = { Icon(Icons.Default.Lock, null, tint = CharcoalMuted) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepOlive, unfocusedBorderColor = BorderStrong, focusedContainerColor = IvorySurface, unfocusedContainerColor = IvorySurface), shape = RoundedCornerShape(13.dp), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { viewModel.login(username, password, onLoginSuccess) }))
                if (uiState.errorMessage != null) {
                    Spacer(Modifier.size(10.dp))
                    Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.size(18.dp))
                PrimaryButton(text = "Se connecter", onClick = { viewModel.login(username, password, onLoginSuccess) }, icon = Icons.AutoMirrored.Filled.Login, loading = uiState.isLoading, modifier = Modifier.fillMaxWidth(), testTag = "btn_login_submit")
                Spacer(Modifier.size(22.dp))
                Text("Accès réservé aux utilisateurs autorisés", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = CharcoalMuted)
            }
        }
    }
}
