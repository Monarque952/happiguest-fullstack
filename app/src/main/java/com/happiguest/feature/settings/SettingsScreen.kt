package com.happiguest.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.ConnectionIndicator
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusActiveGreenBg
import com.happiguest.core.designsystem.theme.StatusActiveGreenBorder
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.domain.model.EventMembership
import com.happiguest.domain.model.MembershipStatus

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Paramètres de l'application",
                subtitle = "Préférences & Diagnostic",
                onBackClick = onBackClick
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.message != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(StatusActiveGreenBg)
                            .border(BorderStroke(1.dp, StatusActiveGreenBorder), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = StatusActiveGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.message ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = StatusActiveGreen
                            )
                        }
                    }
                }
            }

            item {
                EventContextSettingsSection(
                    memberships = uiState.eventMemberships,
                    selectedEventId = uiState.selectedEventId,
                    isLoading = uiState.eventLoading,
                    error = uiState.eventError,
                    onSelect = viewModel::selectEvent,
                    onRetry = viewModel::refreshEvents,
                )
            }

            // Hardware & Scanning Preferences
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Retour sensoriel & Caméra",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingToggleRow(
                            title = "Retour haptique (Vibrations)",
                            subtitle = "Vibrations différenciées selon le résultat du scan",
                            icon = Icons.Default.Vibration,
                            checked = settings.vibrationEnabled,
                            onCheckedChange = { viewModel.setHapticFeedbackEnabled(it) }
                        )

                        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        SettingToggleRow(
                            title = "Signaux sonores",
                            subtitle = "Bip de confirmation ou d'incident lors de l'émargement",
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            checked = settings.soundEnabled,
                            onCheckedChange = { viewModel.setSoundEnabled(it) }
                        )

                        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        SettingToggleRow(
                            title = "Torche permanente",
                            subtitle = "Maintenir la torche allumée en faible luminosité",
                            icon = Icons.Default.FlashOn,
                            checked = settings.autoReturnToScanner,
                            onCheckedChange = { viewModel.setAutoReturnToScanner(it) }
                        )
                    }
                }
            }

            // Operational & Network Status
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Mode Opérationnel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        ConnectionIndicator(state = uiState.connectionState)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "L’état reflète la disponibilité réelle de l’API HappiGuest.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CharcoalMuted
                        )
                    }
                }
            }

            // App Version & Credits
            item {
                FlatContainer {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "HappiGuest ${settings.appVersion}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Backend HappiGuest connecté",
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepOlive,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Le contexte événementiel est sélectionné dans cette page.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CharcoalMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventContextSettingsSection(
    memberships: List<EventMembership>,
    selectedEventId: String?,
    isLoading: Boolean,
    error: String?,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
) {
    FlatContainer {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, tint = DeepOlive, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Événement actif", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CharcoalText)
                    Text("Les données opérationnelles suivent cet événement.", style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (isLoading && memberships.isEmpty()) {
                Text("Chargement de vos événements…", style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
            } else if (memberships.isEmpty() && error == null) {
                Text("Aucun événement actif n’est associé à votre compte.", style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
            } else {
                memberships.filter { it.status == MembershipStatus.ACTIVE }.forEach { membership ->
                    EventSettingRow(
                        membership = membership,
                        selected = membership.eventId == selectedEventId,
                        enabled = !isLoading,
                        onClick = { onSelect(membership.eventId) },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
            error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = StatusBlockedRed)
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryButton(text = "Réessayer", onClick = onRetry, icon = Icons.Default.Refresh)
            }
        }
    }
}

@Composable
private fun EventSettingRow(
    membership: EventMembership,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) StatusActiveGreenBg else IvorySurface)
            .border(
                BorderStroke(1.dp, if (selected) StatusActiveGreenBorder else BorderSubtle),
                RoundedCornerShape(10.dp),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("event_setting_${membership.eventId}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (selected) Icons.Default.Check else Icons.Default.Event,
            contentDescription = if (selected) "Événement sélectionné" else "Sélectionner l’événement",
            tint = if (selected) StatusActiveGreen else DeepOlive,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(membership.eventName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = CharcoalText)
            Text("Rôle : ${membership.role}", style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DeepOlive.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepOlive,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CharcoalMuted
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = IvoryBackground,
                checkedTrackColor = DeepOlive,
                uncheckedThumbColor = IvoryBackground,
                uncheckedTrackColor = BorderSubtle
            )
        )
    }
}
