package com.happiguest.feature.checkin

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.InformationRow
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.component.TableBadge
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.core.util.DateFormatter
import com.happiguest.domain.model.CheckInStatus

@Composable
fun CheckInDetailScreen(
    checkInId: String,
    viewModel: CheckInViewModel,
    onViewInvitationClick: ((String) -> Unit)? = null,
    onReverseClick: ((String) -> Unit)? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(checkInId) {
        viewModel.selectCheckIn(checkInId)
    }

    val checkIn = state.selectedCheckIn

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Détail du passage",
                subtitle = checkIn?.invitationName ?: "Chargement...",
                onBackClick = onBackClick
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier
    ) { innerPadding ->
        if (checkIn == null) {
            LoadingState(message = "Chargement...")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = checkIn.invitationName,
                            style = MaterialTheme.typography.displayMedium,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(12.dp))

                        InformationRow(
                            label = "Statut de l'accès",
                            value = checkIn.status.label,
                            icon = Icons.Default.CheckCircle,
                            valueContent = {
                                Text(
                                    text = checkIn.status.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (checkIn.status == CheckInStatus.ACCEPTED) StatusActiveGreen else StatusBlockedRed
                                )
                            }
                        )

                        if (checkIn.status == CheckInStatus.ACCEPTED) {
                            InformationRow(
                                label = "Personnes admises",
                                value = "${checkIn.countAdmitted} personne(s)",
                                icon = Icons.Default.Badge
                            )
                        } else if (checkIn.refusalReason != null) {
                            InformationRow(
                                label = "Motif du refus",
                                value = checkIn.refusalReason,
                                icon = Icons.AutoMirrored.Filled.Notes
                            )
                        }

                        if (checkIn.tableName != null) {
                            InformationRow(
                                label = "Table d'accueil",
                                value = checkIn.tableName,
                                icon = Icons.Default.TableRestaurant,
                                valueContent = {
                                    TableBadge(tableName = checkIn.tableName)
                                }
                            )
                        }

                        InformationRow(
                            label = "Agent de contrôle",
                            value = checkIn.agentName,
                            icon = Icons.Default.Badge
                        )

                        InformationRow(
                            label = "Date & Heure exacte",
                            value = DateFormatter.formatDateTime(checkIn.timestamp),
                            icon = Icons.Default.Schedule,
                            showDivider = false
                        )
                    }
                }

                if (checkIn.invitationId != null && onViewInvitationClick != null) {
                    PrimaryButton(
                        text = "Voir l'invitation liée",
                        onClick = { onViewInvitationClick(checkIn.invitationId) },
                        testTag = "btn_view_linked_invitation"
                    )
                }

                if (checkIn.status == CheckInStatus.ACCEPTED && onReverseClick != null) {
                    SecondaryButton(
                        text = "Corriger / annuler ce passage",
                        onClick = { onReverseClick(checkIn.id) },
                        testTag = "btn_reverse_checkin"
                    )
                }

                SecondaryButton(
                    text = "Retour à la liste",
                    onClick = onBackClick
                )
            }
        }
    }
}
