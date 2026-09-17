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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.domain.model.InvitationStatus

@Composable
fun InvitationCancelScreen(
    invitationId: String,
    viewModel: InvitationViewModel,
    onCompleted: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var processing by remember { mutableStateOf(false) }

    LaunchedEffect(invitationId) { viewModel.loadInvitationDetail(invitationId) }
    val invitation = state.invitation

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Annuler l'invitation",
                subtitle = invitation?.displayName ?: "Confirmation",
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
                modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Confirmer l'annulation", style = MaterialTheme.typography.titleMedium, color = CharcoalText)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "L'invitation ${invitation.displayName} (${invitation.truncatedQr}) sera refusée lors de tout scan. Cette action est tracée.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = reason,
                            onValueChange = { reason = it; error = null },
                            label = { Text("Motif obligatoire") },
                            supportingText = { error?.let { Text(it) } },
                            isError = error != null,
                            modifier = Modifier.fillMaxWidth().testTag("input_cancel_reason"),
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
                DangerButton(
                    text = "Confirmer l'annulation",
                    icon = Icons.Default.Block,
                    loading = processing,
                    testTag = "btn_confirm_cancel",
                    onClick = {
                        if (reason.isBlank()) {
                            error = "Le motif est obligatoire."
                        } else {
                            processing = true
                            viewModel.changeStatus(
                                invitationId, InvitationStatus.CANCELLED, reason,
                                onSuccess = { processing = false; onCompleted() },
                                onError = { processing = false; error = it }
                            )
                        }
                    }
                )
                SecondaryButton("Retour", onBackClick)
            }
        }
    }
}
