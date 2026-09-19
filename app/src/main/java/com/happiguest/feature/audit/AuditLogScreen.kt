package com.happiguest.feature.audit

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.EmptyState
import com.happiguest.core.designsystem.component.FilterChipRow
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.component.SearchField
import com.happiguest.core.designsystem.theme.BordeauxAccent
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.core.designsystem.theme.StatusPartialOrange
import com.happiguest.core.util.DateFormatter
import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog

@Composable
fun AuditLogScreen(
    viewModel: AuditViewModel,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Journal d'Audit & Sécurité",
                subtitle = "${state.logs.size} trace(s) enregistrée(s)",
                onBackClick = onBackClick
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvorySurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    placeholder = "Rechercher une opération, opérateur..."
                )

                FilterChipRow(
                    items = AuditAction.entries,
                    selectedItem = state.selectedActionFilter,
                    onItemSelected = { viewModel.setActionFilter(it) },
                    labelProvider = { it.label },
                    allLabel = "Toutes les actions"
                )
            }

            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

            if (state.isLoading) {
                LoadingState(message = "Chargement des journaux de sécurité...")
            } else if (state.errorMessage != null && state.logs.isEmpty()) {
                RetryableErrorMessage(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadLogs)
            } else if (state.logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = "Aucune trace trouvée",
                        message = "Aucun événement de sécurité ne correspond aux filtres.",
                        icon = Icons.Default.Security
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    state.errorMessage?.let { message ->
                        RetryableErrorMessage(message = message, onRetry = viewModel::loadLogs)
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = state.logs,
                            key = { it.id }
                        ) { log ->
                            AuditLogItem(log = log)
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogItem(log: AuditLog) {
    val (icon: ImageVector, iconBg: Color, iconColor: Color) = when (log.action) {
        AuditAction.CHECKIN_CREATED -> Triple(Icons.Default.Check, StatusActiveGreen.copy(alpha = 0.12f), StatusActiveGreen)
        AuditAction.CHECKIN_REVERSED -> Triple(Icons.Default.Block, StatusBlockedRed.copy(alpha = 0.12f), StatusBlockedRed)
        AuditAction.INVITATION_BLOCKED -> Triple(Icons.Default.Block, StatusBlockedRed.copy(alpha = 0.12f), StatusBlockedRed)
        AuditAction.INVITATION_UNBLOCKED -> Triple(Icons.Default.LockOpen, StatusActiveGreen.copy(alpha = 0.12f), StatusActiveGreen)
        AuditAction.INVITATION_CREATED,
        AuditAction.INVITATION_UPDATED -> Triple(Icons.Default.Edit, DeepOlive.copy(alpha = 0.12f), DeepOlive)
        AuditAction.UNKNOWN_QR_SCANNED -> Triple(Icons.Default.ReportProblem, StatusPartialOrange.copy(alpha = 0.12f), StatusPartialOrange)
        AuditAction.LOGIN -> Triple(Icons.Default.Security, BordeauxAccent.copy(alpha = 0.12f), BordeauxAccent)
        else -> Triple(Icons.Default.Info, CharcoalMuted.copy(alpha = 0.12f), CharcoalMuted)
    }

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(IvorySurface, shape)
            .border(BorderStroke(1.dp, BorderSubtle), shape)
            .padding(14.dp)
            .testTag("audit_log_${log.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.action.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalText
                    )
                    Text(
                        text = DateFormatter.formatShortTime(log.timestamp),
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalMuted
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = log.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalText
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Opérateur : ${log.userName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CharcoalMuted
                )
            }
        }
    }
}
