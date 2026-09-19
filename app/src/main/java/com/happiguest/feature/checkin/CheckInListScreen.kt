package com.happiguest.feature.checkin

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReportProblem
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
import com.happiguest.core.designsystem.component.TableBadge
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusActiveGreenBg
import com.happiguest.core.designsystem.theme.StatusActiveGreenBorder
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.core.designsystem.theme.StatusBlockedRedBg
import com.happiguest.core.designsystem.theme.StatusBlockedRedBorder
import com.happiguest.core.designsystem.theme.StatusPartialOrange
import com.happiguest.core.designsystem.theme.StatusPartialOrangeBg
import com.happiguest.core.designsystem.theme.StatusPartialOrangeBorder
import com.happiguest.core.util.DateFormatter
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInStatus

@Composable
fun CheckInListScreen(
    viewModel: CheckInViewModel,
    onCheckInClick: (String) -> Unit,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Historique des Entrées",
                subtitle = "${state.checkIns.size} événement(s) enregistré(s)",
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
            // Search & Filter header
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
                    placeholder = "Rechercher un passage, agent, table..."
                )

                FilterChipRow(
                    items = CheckInStatus.entries,
                    selectedItem = state.selectedStatusFilter,
                    onItemSelected = { viewModel.setStatusFilter(it) },
                    labelProvider = { it.label },
                    allLabel = "Tous statuts"
                )
            }

            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

            if (state.isLoading) {
                LoadingState(message = "Chargement de l'historique...")
            } else if (state.errorMessage != null && state.checkIns.isEmpty()) {
                RetryableErrorMessage(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadCheckIns)
            } else if (state.checkIns.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = "Aucune entrée trouvée",
                        message = "Aucun passage ne correspond aux filtres actuels.",
                        icon = Icons.Default.History
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    state.errorMessage?.let { message ->
                        RetryableErrorMessage(message = message, onRetry = viewModel::loadCheckIns)
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = state.checkIns,
                            key = { it.id }
                        ) { checkIn ->
                            CheckInListItem(
                                checkIn = checkIn,
                                onClick = { onCheckInClick(checkIn.id) }
                            )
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
fun CheckInListItem(
    checkIn: CheckIn,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon: ImageVector, iconBg, iconTint, borderCol) = when (checkIn.status) {
        CheckInStatus.ACCEPTED -> Quad(Icons.Default.Check, StatusActiveGreenBg, StatusActiveGreen, StatusActiveGreenBorder)
        CheckInStatus.REFUSED -> Quad(Icons.Default.Block, StatusBlockedRedBg, StatusBlockedRed, StatusBlockedRedBorder)
        CheckInStatus.INCIDENT -> Quad(Icons.Default.ReportProblem, StatusPartialOrangeBg, StatusPartialOrange, StatusPartialOrangeBorder)
        CheckInStatus.REVERSED -> Quad(Icons.Default.Info, CharcoalMuted.copy(alpha = 0.12f), CharcoalMuted, BorderSubtle)
    }

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(IvorySurface, shape)
            .border(BorderStroke(1.dp, BorderSubtle), shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("checkin_item_${checkIn.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg)
                    .border(BorderStroke(1.dp, borderCol), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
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
                        text = checkIn.invitationName,
                        style = MaterialTheme.typography.titleLarge,
                        color = CharcoalText
                    )
                    Text(
                        text = DateFormatter.formatShortTime(checkIn.timestamp),
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalMuted
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (checkIn.status == CheckInStatus.ACCEPTED) {
                        Text(
                            text = "${checkIn.countAdmitted} personne(s) admise(s)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = StatusActiveGreen
                        )
                    } else {
                        Text(
                            text = checkIn.refusalReason ?: "Accès refusé",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusBlockedRed
                        )
                    }

                    if (checkIn.tableName != null) {
                        TableBadge(tableName = checkIn.tableName)
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Agent : ${checkIn.agentName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CharcoalMuted
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = CharcoalMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
