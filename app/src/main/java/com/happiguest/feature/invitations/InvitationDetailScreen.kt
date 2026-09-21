package com.happiguest.feature.invitations

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.GuestRow
import com.happiguest.core.designsystem.component.InformationRow
import com.happiguest.core.designsystem.component.InvitationTypeBadge
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.component.SectionHeader
import com.happiguest.core.designsystem.component.StatusBadge
import com.happiguest.core.designsystem.component.TableBadge
import com.happiguest.core.designsystem.theme.BordeauxAccent
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.util.DateFormatter
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.User

@Composable
fun InvitationDetailScreen(
    invitationId: String,
    viewModel: InvitationViewModel,
    currentUser: User?,
    onEditClick: (String) -> Unit,
    onManualCheckInClick: (String) -> Unit,
    onBlockClick: (String) -> Unit,
    onCancelClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val canViewFullQr = currentUser?.role?.canViewFullQr == true
    val state by viewModel.detailState.collectAsStateWithLifecycle()

    LaunchedEffect(invitationId) {
        viewModel.loadInvitationDetail(invitationId)
    }

    val invitation = state.invitation

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Détails de l'invitation",
                subtitle = invitation?.displayName ?: "Chargement...",
                onBackClick = onBackClick,
                actions = {
                    if (invitation != null && currentUser?.role?.canEditInvitation == true) {
                        IconButton(
                            onClick = { onEditClick(invitation.id) },
                            modifier = Modifier.testTag("btn_edit_invitation")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Modifier",
                                tint = CharcoalText
                            )
                        }
                    }
                }
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingState(message = "Chargement des détails...")
        } else if (invitation == null && state.errorMessage != null) {
            RetryableErrorMessage(
                message = state.errorMessage.orEmpty(),
                onRetry = { viewModel.loadInvitationDetail(invitationId) },
                modifier = Modifier.padding(innerPadding),
            )
        } else if (invitation == null) {
            LoadingState(message = "Invitation introuvable")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.errorMessage?.let { message ->
                    item {
                        RetryableErrorMessage(
                            message = message,
                            onRetry = { viewModel.loadInvitationDetail(invitationId) },
                        )
                    }
                }

                // Header overview
                item {
                    FlatContainer {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InvitationTypeBadge(type = invitation.type)
                                StatusBadge(status = invitation.computedStatus)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = invitation.displayName,
                                style = MaterialTheme.typography.displayMedium,
                                color = CharcoalText
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                StatBox(label = "Capacité", value = "${invitation.capacity}")
                                StatBox(label = "Admis", value = "${invitation.admittedCount}")
                                StatBox(label = "Restant", value = "${invitation.remainingCount}")
                            }
                        }
                    }
                }

                // Check-in shortcut if eligible
                if (invitation.canAdmitGuests) {
                    item {
                        PrimaryButton(
                            text = "Valider l'entrée (${invitation.remainingCount} place(s) restante(s))",
                            onClick = { onManualCheckInClick(invitation.qrValue) },
                            icon = Icons.Default.Check,
                            testTag = "btn_detail_manual_checkin"
                        )
                    }
                }

                // QR Code info card
                item {
                    FlatContainer {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = null,
                                        tint = DeepOlive,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Code QR attribué",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CharcoalText
                                    )
                                }

                                if (canViewFullQr) {
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(invitation.qrValue))
                                            Toast.makeText(context, "Code QR copié", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copier",
                                            tint = CharcoalMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(IvorySurfaceAlt)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (canViewFullQr) invitation.qrValue else invitation.truncatedQr,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = DeepOlive
                                )
                            }
                        }
                    }
                }

                // Details & Table Placement
                item {
                    FlatContainer {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Informations d'accueil",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalText
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            InformationRow(
                                label = "Table assignée",
                                value = invitation.tableName.ifBlank { "Non assignée" },
                                icon = Icons.Default.TableRestaurant,
                                valueContent = {
                                    TableBadge(tableName = invitation.tableName)
                                }
                            )

                            if (invitation.phone.isNotBlank()) {
                                InformationRow(
                                    label = "Téléphone",
                                    value = invitation.phone,
                                    icon = Icons.Default.Phone
                                )
                            }

                            if (invitation.notes.isNotBlank()) {
                                InformationRow(
                                    label = "Notes / Protocole",
                                    value = invitation.notes,
                                    icon = Icons.AutoMirrored.Filled.Notes
                                )
                            }

                            InformationRow(
                                label = "Créée le",
                                value = DateFormatter.formatDateTime(invitation.createdAt),
                                showDivider = false
                            )
                        }
                    }
                }

                // Individual Guests list
                if (invitation.guests.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Membres du groupe (${invitation.guests.size})",
                            subtitle = "Liste nominative des invités"
                        )
                    }

                    itemsIndexed(invitation.guests) { index, guest ->
                        GuestRow(
                            guest = guest,
                            index = index
                        )
                    }
                }

                // Admission Log History for this Invitation
                if (state.checkIns.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Historique des passages (${state.checkIns.size})",
                            subtitle = "Mouvements enregistrés à l'entrée"
                        )
                    }

                    itemsIndexed(state.checkIns) { _, checkIn ->
                        FlatContainer {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${checkIn.countAdmitted} personne(s) admise(s)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StatusActiveGreen
                                    )
                                    Text(
                                        text = "Par ${checkIn.agentName} • ${DateFormatter.formatDateTime(checkIn.timestamp)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CharcoalMuted
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusActiveGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Management Actions
                item {
                    SectionHeader(title = "Gestion & Sécurité")
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (currentUser?.role?.canEditInvitation == true) {
                            SecondaryButton(
                                text = "Modifier les informations",
                                onClick = { onEditClick(invitation.id) },
                                icon = Icons.Default.Edit,
                                testTag = "btn_action_edit"
                            )
                        }

                        if (currentUser?.role?.canBlockInvitation == true && invitation.status == InvitationStatus.BLOCKED) {
                            SecondaryButton(
                                text = "Débloquer l'invitation",
                                onClick = { onBlockClick(invitation.id) },
                                icon = Icons.Default.LockOpen,
                                testTag = "btn_action_unblock"
                            )
                        } else if (currentUser?.role?.canBlockInvitation == true) {
                            SecondaryButton(
                                text = "Bloquer l'invitation",
                                onClick = { onBlockClick(invitation.id) },
                                icon = Icons.Default.Block,
                                testTag = "btn_action_block"
                            )
                        }

                        if (currentUser?.role?.canCancelInvitation == true && invitation.status != InvitationStatus.CANCELLED) {
                            DangerButton(
                                text = "Annuler l'invitation",
                                onClick = { onCancelClick(invitation.id) },
                                icon = Icons.Default.Block,
                                testTag = "btn_action_cancel"
                            )
                        }

                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 22.sp),
            color = DeepOlive
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = CharcoalMuted
        )
    }
}
