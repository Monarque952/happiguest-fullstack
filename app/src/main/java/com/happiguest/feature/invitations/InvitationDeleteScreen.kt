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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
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
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.StatusBlockedRed

@Composable
fun InvitationDeleteScreen(
    invitationId: String,
    viewModel: InvitationViewModel,
    onDeleted: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    var isDeleting by remember { mutableStateOf(false) }

    LaunchedEffect(invitationId) {
        viewModel.loadInvitationDetail(invitationId)
    }

    val invitation = state.invitation

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Supprimer l'invitation",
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
                            text = "Confirmer la suppression irréversible",
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusBlockedRed
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Êtes-vous sûr de vouloir supprimer l'invitation de \"${invitation.displayName}\" (${invitation.truncatedQr}) ?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Attention : Cette action effacera le QR code attribué et libèrera les places (${invitation.capacity} pers.) de la ${invitation.tableName}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )
                    }
                }

                DangerButton(
                    text = "Oui, supprimer définitivement",
                    onClick = {
                        isDeleting = true
                        viewModel.deleteInvitation(
                            invitationId = invitationId,
                            onSuccess = {
                                isDeleting = false
                                onDeleted()
                            },
                            onError = { isDeleting = false }
                        )
                    },
                    icon = Icons.Default.Delete,
                    loading = isDeleting,
                    testTag = "btn_confirm_delete_invitation"
                )

                SecondaryButton(
                    text = "Annuler et conserver",
                    onClick = onBackClick,
                    testTag = "btn_cancel_delete_invitation"
                )
            }
        }
    }
}
