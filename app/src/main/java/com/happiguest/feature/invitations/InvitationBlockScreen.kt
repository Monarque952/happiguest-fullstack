package com.happiguest.feature.invitations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.domain.model.InvitationStatus

@Composable
fun InvitationBlockScreen(
    invitationId: String,
    viewModel: InvitationViewModel,
    onCompleted: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    var reasonInput by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(invitationId) {
        viewModel.loadInvitationDetail(invitationId)
    }

    val invitation = state.invitation
    val isCurrentlyBlocked = invitation?.status == InvitationStatus.BLOCKED
    val actionTitle = if (isCurrentlyBlocked) "Débloquer l'invitation" else "Bloquer l'invitation"

    Scaffold(
        topBar = {
            AppTopBar(
                title = actionTitle,
                subtitle = invitation?.displayName ?: "Chargement...",
                onBackClick = onBackClick
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier
    ) { innerPadding ->
        if (state.isLoading || invitation == null) {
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
                            text = if (isCurrentlyBlocked) "Autoriser à nouveau l'accès" else "Interdiction temporaire d'accès",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isCurrentlyBlocked) {
                                "En débloquant cette invitation, les agents à l'accueil pourront à nouveau scanner et admettre les personnes associées."
                            } else {
                                "En bloquant cette invitation, tout scan aux portes affichera un avertissement rouge et refusera l'admission sans accord d'un superviseur."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = reasonInput,
                            onValueChange = { reasonInput = it; errorMessage = null },
                            label = { Text("Motif de l'opération (pour le journal d'audit)") },
                            supportingText = { errorMessage?.let { Text(it) } },
                            isError = errorMessage != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_block_reason"),
                            singleLine = false,
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepOlive,
                                unfocusedBorderColor = BorderStrong,
                                focusedContainerColor = IvorySurface,
                                unfocusedContainerColor = IvorySurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                if (isCurrentlyBlocked) {
                    PrimaryButton(
                        text = "Confirmer le déblocage",
                        onClick = {
                            isProcessing = true
                            viewModel.changeStatus(
                                invitationId = invitationId,
                                newStatus = if (invitation.admittedCount > 0) InvitationStatus.PARTIALLY_USED else InvitationStatus.ACTIVE,
                                reason = reasonInput.ifBlank { "Déblocage manuel" },
                                onSuccess = {
                                    isProcessing = false
                                    onCompleted()
                                },
                                onError = {
                                    isProcessing = false
                                    errorMessage = it
                                }
                            )
                        },
                        icon = Icons.Default.LockOpen,
                        loading = isProcessing,
                        testTag = "btn_confirm_unblock"
                    )
                } else {
                    DangerButton(
                        text = "Confirmer le blocage immédiat",
                        onClick = {
                            isProcessing = true
                            viewModel.changeStatus(
                                invitationId = invitationId,
                                newStatus = InvitationStatus.BLOCKED,
                                reason = reasonInput.ifBlank { "Blocage de sécurité" },
                                onSuccess = {
                                    isProcessing = false
                                    onCompleted()
                                },
                                onError = {
                                    isProcessing = false
                                    errorMessage = it
                                }
                            )
                        },
                        icon = Icons.Default.Block,
                        testTag = "btn_confirm_block"
                    )
                }

                SecondaryButton(
                    text = "Annuler",
                    onClick = onBackClick,
                    testTag = "btn_cancel_block"
                )
            }
        }
    }
}
