package com.happiguest.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.component.ConnectionIndicator
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SectionHeader
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.theme.BordeauxAccent
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.DeepOliveDark
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusActiveGreenBg
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.core.designsystem.theme.StatusPartialOrange
import com.happiguest.core.designsystem.theme.StatusUsedGray
import com.happiguest.feature.checkin.CheckInListItem

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    activeEventName: String? = null,
    onNavigateToScanner: () -> Unit,
    onNavigateToInvitations: () -> Unit,
    onNavigateToTables: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToAudit: () -> Unit,
    onNavigateToCheckIns: () -> Unit,
    onCheckInClick: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats = state.statistics

    Scaffold(
        topBar = {
            DashboardHeader(
                eventInfo = state.eventInfo.copy(
                    title = activeEventName ?: "Événement actif",
                    dateText = "Données en temps réel",
                    venue = "",
                ),
                connectionState = state.connectionState,
                currentUser = state.currentUser,
                onProfileClick = onNavigateToProfile,
                onSettingsClick = onNavigateToSettings
            )
        },
        containerColor = IvoryBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Big HERO Scanner Action
            item {
                HeroScannerButton(
                    onScanClick = onNavigateToScanner
                )
            }

            state.errorMessage?.let { message ->
                item {
                    RetryableErrorMessage(message = message, onRetry = viewModel::retry)
                }
            }

            // Main KPI Cards (2x2 Flat Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiBox(
                            title = "Invités Admis",
                            value = "${stats.admittedGuests}",
                            subtitle = "sur ${stats.expectedGuests} attendus",
                            accentColor = StatusActiveGreen,
                            modifier = Modifier.weight(1f)
                        )
                        KpiBox(
                            title = "Restants à Entrer",
                            value = "${stats.remainingGuests}",
                            subtitle = "personnes en attente",
                            accentColor = StatusPartialOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiBox(
                            title = "Taux de Remplissage",
                            value = "${stats.checkInPercentage.toInt()}%",
                            subtitle = "de la salle",
                            accentColor = DeepOlive,
                            modifier = Modifier.weight(1f)
                        )
                        KpiBox(
                            title = "Total Invitations",
                            value = "${stats.totalInvitations}",
                            subtitle = "${stats.usedInvitations} terminées",
                            accentColor = BordeauxAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Real-Time Progress Bar
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progression des Entrées",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalText
                            )
                            Text(
                                text = "${stats.admittedGuests} / ${stats.expectedGuests} personnes",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepOlive
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val ratio = if (stats.expectedGuests > 0) stats.admittedGuests.toFloat() / stats.expectedGuests.toFloat() else 0f

                        LinearProgressIndicator(
                            progress = { ratio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = DeepOlive,
                            trackColor = IvorySurfaceAlt
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Status counts row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusCountText(label = "Actives", count = stats.activeInvitations, color = StatusActiveGreen)
                            StatusCountText(label = "Partielles", count = stats.partiallyUsedInvitations, color = StatusPartialOrange)
                            StatusCountText(label = "Complètes", count = stats.usedInvitations, color = StatusUsedGray)
                            if (stats.blockedInvitations > 0) {
                                StatusCountText(label = "Bloquées", count = stats.blockedInvitations, color = StatusBlockedRed)
                            }
                        }
                    }
                }
            }

            // Quick Nav Hub
            item {
                SectionHeader(title = "Modules & Accès Rapide")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val role = state.currentUser?.role
                    if (role?.canManageInvitations == true) {
                        QuickNavRow(
                            title = "Invitations nominatives",
                            subtitle = "Recherche, filtres et ajout d'invités",
                            icon = Icons.Default.People,
                            onClick = onNavigateToInvitations
                        )
                    }
                    if (role?.canManageTables == true) {
                        QuickNavRow(
                            title = "Plan de table",
                            subtitle = "Occupation des tables et répartition",
                            icon = Icons.Default.TableRestaurant,
                            onClick = onNavigateToTables
                        )
                    }
                    if (role?.canViewStatistics == true) {
                        QuickNavRow(
                            title = "Statistiques avancées",
                            subtitle = "Métriques détaillées en temps réel",
                            icon = Icons.Default.Assessment,
                            onClick = onNavigateToStatistics
                        )
                    }
                    if (role?.canViewAudit == true) {
                        QuickNavRow(
                            title = "Journal d'Audit & Sécurité",
                            subtitle = "Traçabilité des scans et opérations",
                            icon = Icons.Default.Security,
                            onClick = onNavigateToAudit
                        )
                    }
                }
            }

            // Recent Check-Ins
            if (state.recentCheckIns.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Derniers Passages",
                        subtitle = "Flux direct de la porte d'entrée",
                        actionLabel = "Voir tout",
                        onActionClick = onNavigateToCheckIns
                    )
                }

                items(items = state.recentCheckIns, key = { it.id }) { checkIn ->
                    CheckInListItem(
                        checkIn = checkIn,
                        onClick = { onCheckInClick(checkIn.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun HeroScannerButton(
    onScanClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DeepOlive, shape)
            .border(BorderStroke(1.dp, DeepOliveDark), shape)
            .clickable(onClick = onScanClick)
            .padding(20.dp)
            .testTag("btn_hero_scan")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(IvoryBackground.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = IvoryBackground,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CONTRÔLE D'ACCÈS",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = IvoryBackground.copy(alpha = 0.7f)
                )
                Text(
                    text = "Scanner un invité",
                    style = MaterialTheme.typography.headlineMedium.copy(color = IvoryBackground)
                )
                Text(
                    text = "Caméra instantanée + validation rapide",
                    style = MaterialTheme.typography.bodyMedium.copy(color = IvoryBackground.copy(alpha = 0.85f))
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = IvoryBackground,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun KpiBox(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(vertical = 10.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = CharcoalSubtext
            )
        }
    }
}

@Composable
private fun StatusCountText(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$label : $count",
            style = MaterialTheme.typography.bodyMedium,
            color = CharcoalSubtext
        )
    }
}

@Composable
private fun QuickNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(IvorySurfaceAlt),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepOlive,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalMuted
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = CharcoalMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
    }
}

@Composable
private fun DashboardHeader(
    eventInfo: com.happiguest.domain.model.EventInfo,
    connectionState: com.happiguest.domain.model.ConnectionState,
    currentUser: com.happiguest.domain.model.User?,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IvorySurface)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = eventInfo.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DeepOliveDark
                    )
                    Text(
                        text = listOf(eventInfo.dateText, eventInfo.venue)
                            .filter(String::isNotBlank)
                            .joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalSubtext
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConnectionIndicator(state = connectionState)

                    androidx.compose.material3.IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Paramètres",
                            tint = CharcoalMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    androidx.compose.material3.IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profil",
                            tint = DeepOlive,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            if (currentUser != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onProfileClick),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Opérateur : ${currentUser.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CharcoalMuted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StatusActiveGreenBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = currentUser.role.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusActiveGreen
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
    }
}
