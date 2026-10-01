package com.happiguest.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp)
            .testTag("no_active_event_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = "Aucun événement sélectionné",
            tint = DeepOlive,
        )
        Text(
            text = "Sélectionnez un événement pour commencer",
            style = MaterialTheme.typography.titleMedium,
            color = DeepOlive,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Les invitations, entrées et statistiques seront affichées pour l’événement choisi.",
            style = MaterialTheme.typography.bodyMedium,
            color = CharcoalMuted,
            textAlign = TextAlign.Center,
        )
        PrimaryButton(
            text = "Ouvrir les paramètres",
            onClick = onOpenSettings,
            testTag = "open_event_settings_button",
        )
    }
}
