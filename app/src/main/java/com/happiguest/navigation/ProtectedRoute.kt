package com.happiguest.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.IvoryBackground

@Composable
fun ProtectedRoute(
    allowed: Boolean,
    onBackClick: () -> Unit,
    content: @Composable () -> Unit
) {
    if (allowed) {
        content()
    } else {
        Scaffold(
            topBar = { AppTopBar(title = "Accès protégé", onBackClick = onBackClick) },
            containerColor = IvoryBackground
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                androidx.compose.material3.Icon(Icons.Default.Lock, contentDescription = null)
                Text("Cette fonction n'est pas disponible pour votre rôle.", style = MaterialTheme.typography.bodyLarge)
                SecondaryButton(text = "Retour", onClick = onBackClick)
            }
        }
    }
}
