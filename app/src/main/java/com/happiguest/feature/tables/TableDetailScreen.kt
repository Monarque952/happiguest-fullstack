package com.happiguest.feature.tables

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.EmptyState
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.InformationRow
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.component.SectionHeader
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.feature.invitations.InvitationListItem

@Composable
fun TableDetailScreen(
    tableId: String,
    viewModel: TableViewModel,
    onEditClick: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    onInvitationClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()

    LaunchedEffect(tableId) {
        viewModel.loadTableDetail(tableId)
    }

    val table = state.table

    Scaffold(
        topBar = {
            AppTopBar(
                title = table?.name ?: "Détails de la table",
                subtitle = "Capacité et liste des assignations",
                onBackClick = onBackClick,
                actions = {
                    if (table != null) {
                        IconButton(
                            onClick = { onEditClick(table.id) },
                            modifier = Modifier.testTag("btn_edit_table")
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
            LoadingState(message = "Chargement des données de la table...")
        } else if (table == null && state.errorMessage != null) {
            RetryableErrorMessage(
                message = state.errorMessage.orEmpty(),
                onRetry = { viewModel.loadTableDetail(tableId) },
                modifier = Modifier.padding(innerPadding),
            )
        } else if (table == null) {
            LoadingState(message = "Table introuvable")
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
                            onRetry = { viewModel.loadTableDetail(tableId) },
                        )
                    }
                }

                // Table Summary Card
                item {
                    FlatContainer {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = table.name,
                                style = MaterialTheme.typography.displayMedium,
                                color = CharcoalText
                            )

                            if (table.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = table.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                TableStatItem(label = "Capacité max", value = "${table.capacity ?: "Libre"}")
                                TableStatItem(label = "Places assignées", value = "${table.assignedGuestsCount}")
                                TableStatItem(label = "Invitations", value = "${state.seatedInvitations.size}")
                            }
                        }
                    }
                }

                // Seated Invitations Section
                item {
                    SectionHeader(
                        title = "Invitations à cette table (${state.seatedInvitations.size})",
                        subtitle = "Liste des personnes attendues"
                    )
                }

                if (state.seatedInvitations.isEmpty()) {
                    item {
                        EmptyState(
                            title = "Aucun invité assigné",
                            message = "Aucune invitation n'est actuellement liée à cette table.",
                            icon = Icons.Default.TableRestaurant
                        )
                    }
                } else {
                    items(
                        items = state.seatedInvitations,
                        key = { it.id }
                    ) { invitation ->
                        InvitationListItem(
                            invitation = invitation,
                            onClick = { onInvitationClick(invitation.id) }
                        )
                    }
                }

                // Admin Actions
                item {
                    SectionHeader(title = "Gestion de la table")
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryButton(
                            text = "Modifier la table",
                            onClick = { onEditClick(table.id) },
                            icon = Icons.Default.Edit,
                            testTag = "btn_action_edit_table"
                        )

                        DangerButton(
                            text = "Supprimer cette table",
                            onClick = { onDeleteClick(table.id) },
                            icon = Icons.Default.Delete,
                            testTag = "btn_action_delete_table"
                        )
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
private fun TableStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = DeepOlive
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = CharcoalMuted
        )
    }
}
