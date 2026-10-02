package com.happiguest.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.DeepOlive

@Composable
fun NoActiveEventState(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("no_active_event_state")
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = "Aucun événement sélectionné",
            tint = DeepOlive,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Sélectionnez un événement pour commencer",
            style = MaterialTheme.typography.titleMedium,
            color = DeepOlive,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Les invitations, entrées et statistiques seront affichées pour l’événement choisi.",
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = CharcoalMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(28.dp))
        PrimaryButton(
            text = "Ouvrir les paramètres",
            onClick = onOpenSettings,
            testTag = "open_event_settings_button",
        )
    }
}
