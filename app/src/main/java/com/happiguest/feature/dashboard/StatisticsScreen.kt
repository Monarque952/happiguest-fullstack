package com.happiguest.feature.dashboard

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.SectionHeader
import com.happiguest.core.designsystem.theme.BordeauxAccent
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.core.designsystem.theme.StatusPartialOrange
import com.happiguest.core.designsystem.theme.StatusUsedGray

@Composable
fun StatisticsScreen(
    viewModel: DashboardViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats = state.statistics

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Statistiques d'Accueil",
                subtitle = "Métriques d'affluence et de contrôle",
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
            // General overview
            item {
                SectionHeader(
                    title = "Flux Global des Invités",
                    subtitle = "Statut en temps réel des admissions"
                )
            }

            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Taux de présence global",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalText
                            )
                            Text(
                                text = "${stats.checkInPercentage.toInt()}%",
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp),
                                color = DeepOlive
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val ratio = if (stats.expectedGuests > 0) stats.admittedGuests.toFloat() / stats.expectedGuests.toFloat() else 0f

                        LinearProgressIndicator(
                            progress = { ratio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = DeepOlive,
                            trackColor = IvorySurfaceAlt
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(14.dp))

                        StatMetricRow(label = "Total invités attendus", value = "${stats.expectedGuests} pers.")
                        StatMetricRow(label = "Invités déjà entrés", value = "${stats.admittedGuests} pers.", color = StatusActiveGreen)
                        StatMetricRow(label = "Invités restants à accueillir", value = "${stats.remainingGuests} pers.", color = StatusPartialOrange)
                        StatMetricRow(label = "Total des refus à l'entrée", value = "${stats.refusedAttempts} incident(s)", color = if (stats.refusedAttempts > 0) StatusBlockedRed else CharcoalText)
                    }
                }
            }

            // Invitations by Status
            item {
                SectionHeader(
                    title = "État des Invitations (${stats.totalInvitations})",
                    subtitle = "Répartition selon l'utilisation des QR codes"
                )
            }

            item {
                FlatContainer {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressBarItem(
                            label = "Actives (non encore utilisées)",
                            count = stats.activeInvitations,
                            total = stats.totalInvitations,
                            color = StatusActiveGreen
                        )
                        ProgressBarItem(
                            label = "Partiellement utilisées (groupe)",
                            count = stats.partiallyUsedInvitations,
                            total = stats.totalInvitations,
                            color = StatusPartialOrange
                        )
                        ProgressBarItem(
                            label = "Complètement utilisées",
                            count = stats.usedInvitations,
                            total = stats.totalInvitations,
                            color = StatusUsedGray
                        )
                        if (stats.blockedInvitations > 0) {
                            ProgressBarItem(
                                label = "Bloquées",
                                count = stats.blockedInvitations,
                                total = stats.totalInvitations,
                                color = StatusBlockedRed
                            )
                        }
                    }
                }
            }

            // Category type breakdown
            item {
                SectionHeader(
                    title = "Répartition par Type de Billet",
                    subtitle = "Single, Couple et Famille/Groupe"
                )
            }

            item {
                FlatContainer {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TypeBreakdownRow(
                            label = "Invitations Individuelles (Single)",
                            invitationsCount = 12,
                            guestsCount = 12
                        )
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        TypeBreakdownRow(
                            label = "Invitations Couple",
                            invitationsCount = 15,
                            guestsCount = 30
                        )
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        TypeBreakdownRow(
                            label = "Invitations Famille / Groupe",
                            invitationsCount = 6,
                            guestsCount = 26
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

@Composable
private fun StatMetricRow(
    label: String,
    value: String,
    color: Color = CharcoalText
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = CharcoalMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
private fun ProgressBarItem(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val progress = if (total > 0) count.toFloat() / total.toFloat() else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalText
            )
            Text(
                text = "$count (${(progress * 100).toInt()}%)",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = IvorySurfaceAlt
        )
    }
}

@Composable
private fun TypeBreakdownRow(
    label: String,
    invitationsCount: Int,
    guestsCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalText
            )
            Text(
                text = "$invitationsCount invitation(s)",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalMuted
            )
        }
        Text(
            text = "$guestsCount places",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = DeepOlive
        )
    }
}
