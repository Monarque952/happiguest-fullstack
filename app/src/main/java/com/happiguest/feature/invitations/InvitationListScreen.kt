package com.happiguest.feature.invitations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.EmptyState
import com.happiguest.core.designsystem.component.FilterChipRow
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.InvitationTypeBadge
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.component.SearchField
import com.happiguest.core.designsystem.component.StatusBadge
import com.happiguest.core.designsystem.component.TableBadge
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType

@Composable
fun InvitationListScreen(
    viewModel: InvitationViewModel,
    onInvitationClick: (String) -> Unit,
    onCreateInvitationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Invitations",
                subtitle = "${state.invitations.size} invitation(s) trouvée(s)"
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateInvitationClick,
                containerColor = DeepOlive,
                contentColor = IvoryBackground,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier.testTag("fab_create_invitation")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter une invitation",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        containerColor = IvoryBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search & Filters Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvorySurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    placeholder = "Rechercher par nom, table, QR ou tél..."
                )

                // Status filter row
                FilterChipRow(
                    items = InvitationStatus.entries,
                    selectedItem = state.selectedStatusFilter,
                    onItemSelected = { viewModel.setStatusFilter(it) },
                    labelProvider = { it.label },
                    allLabel = "Tous statuts"
                )

                // Type filter row
                FilterChipRow(
                    items = InvitationType.entries,
                    selectedItem = state.selectedTypeFilter,
                    onItemSelected = { viewModel.setTypeFilter(it) },
                    labelProvider = { it.label },
                    allLabel = "Tous types"
                )
            }

            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

            // Content List
            if (state.isLoading) {
                LoadingState(message = "Chargement des invitations...")
            } else if (state.errorMessage != null && state.invitations.isEmpty()) {
                RetryableErrorMessage(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadInvitations)
            } else if (state.invitations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = "Aucune invitation trouvée",
                        message = "Aucun invité ne correspond aux critères de recherche actuels.",
                        icon = Icons.Default.PersonSearch
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    state.errorMessage?.let { message ->
                        RetryableErrorMessage(message = message, onRetry = viewModel::loadInvitations)
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = state.invitations,
                            key = { it.id }
                        ) { invitation ->
                            InvitationListItem(
                                invitation = invitation,
                                onClick = { onInvitationClick(invitation.id) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(72.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvitationListItem(
    invitation: Invitation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(IvorySurface, shape)
            .border(BorderStroke(1.dp, BorderSubtle), shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("invitation_item_${invitation.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = invitation.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = CharcoalText,
                    modifier = Modifier.weight(1f)
                )

                StatusBadge(status = invitation.computedStatus)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InvitationTypeBadge(type = invitation.type)
                TableBadge(tableName = invitation.tableName)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = null,
                        tint = CharcoalMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Admis : ${invitation.admittedCount}/${invitation.capacity}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = CharcoalText
                    )
                    if (invitation.remainingCount > 0 && invitation.computedStatus.isUsable) {
                        Text(
                            text = " (${invitation.remainingCount} restant)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepOlive
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = invitation.truncatedQr,
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = CharcoalMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
