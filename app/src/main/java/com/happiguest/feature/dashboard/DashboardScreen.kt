package com.happiguest.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.ActiveEventBanner
import com.happiguest.core.designsystem.component.BrandWordmark
import com.happiguest.core.designsystem.component.ConnectionIndicator
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.HappiGuestBrand
import com.happiguest.core.designsystem.theme.HappiGuestBrandSoft
import com.happiguest.core.designsystem.theme.HappiGuestInk
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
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
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats = state.statistics
    LazyColumn(
        modifier = modifier.fillMaxSize().background(IvoryBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val compact = maxWidth < 340.dp || LocalDensity.current.fontScale > 1.3f
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrandWordmark()
                        Row { HeaderAction(onNavigateToSettings, onNavigateToProfile) }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        BrandWordmark(modifier = Modifier.weight(1f))
                        HeaderAction(onNavigateToSettings, onNavigateToProfile)
                    }
                }
            }
        }
        if (!activeEventName.isNullOrBlank()) item { ActiveEventBanner(eventName = activeEventName) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Vue d’ensemble", style = MaterialTheme.typography.headlineLarge, color = HappiGuestInk)
                Text("Votre événement, en temps réel", style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
                ConnectionIndicator(state = state.connectionState)
            }
        }
        item {
            FlatContainer(backgroundColor = HappiGuestInk, borderColor = HappiGuestInk, padding = 24.dp,
                onClick = onNavigateToScanner, modifier = Modifier.testTag("btn_hero_scan")) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("CONTRÔLE D’ACCÈS", style = MaterialTheme.typography.labelSmall, color = HappiGuestBrandSoft)
                        Text("Scanner une invitation", style = MaterialTheme.typography.titleLarge, color = IvorySurface)
                        Text("Vérifier le QR et accueillir les invités", style = MaterialTheme.typography.bodyMedium, color = IvorySurface.copy(alpha = .8f))
                    }
                    Box(Modifier.size(48.dp).background(HappiGuestBrand, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCodeScanner, null, tint = IvorySurface, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
        if (state.isLoading) item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Actualisation des données…", style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = HappiGuestBrand, trackColor = HappiGuestBrandSoft)
            }
        }
        state.errorMessage?.let { item { RetryableErrorMessage(message = it, onRetry = viewModel::retry) } }
        item {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth < 320.dp || LocalDensity.current.fontScale > 1.3f) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiBox("Invités admis", "${stats.admittedGuests}", "sur ${stats.expectedGuests} attendus", HappiGuestInk)
                        KpiBox("Restants", "${stats.remainingGuests}", "personnes à accueillir", HappiGuestBrand)
                    }
                } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiBox("Invités admis", "${stats.admittedGuests}", "sur ${stats.expectedGuests} attendus", HappiGuestInk, Modifier.weight(1f))
                    KpiBox("Restants", "${stats.remainingGuests}", "personnes à accueillir", HappiGuestBrand, Modifier.weight(1f))
                }
            }
        }
        item {
            Column {
                Text("Derniers passages", style = MaterialTheme.typography.titleLarge, color = HappiGuestInk)
                TextButton(onClick = onNavigateToCheckIns) { Text("Voir tout l’historique") }
            }
        }
        if (state.recentCheckIns.isEmpty() && !state.isLoading && state.checkInsErrorMessage == null) item {
            FlatContainer { Text("Aucun passage enregistré pour le moment.", style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted) }
        }
        items(state.recentCheckIns, key = { it.id }) { checkIn ->
            CheckInListItem(checkIn = checkIn, onClick = { onCheckInClick(checkIn.id) })
        }
        item {
            FlatContainer(padding = 20.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Progression des entrées", style = MaterialTheme.typography.titleLarge, color = HappiGuestInk)
                    Text("${stats.checkInPercentage.toInt()} %", style = MaterialTheme.typography.headlineLarge, color = HappiGuestBrand)
                    Text("${stats.admittedGuests} sur ${stats.expectedGuests} personnes attendues", style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
                    val progress = (stats.checkInPercentage / 100f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(HappiGuestBrandSoft)
                    ) {
                        if (progress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(HappiGuestBrand)
                            )
                        }
                    }
                    Text("${stats.totalInvitations} invitations", style = MaterialTheme.typography.titleMedium, color = HappiGuestInk)
                    Text("${stats.activeInvitations} actives · ${stats.partiallyUsedInvitations} partielles\n${stats.usedInvitations} complètes · ${stats.blockedInvitations} bloquées",
                        style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
                }
            }
        }
        item { Text("Vos outils", style = MaterialTheme.typography.titleLarge, color = HappiGuestInk) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val role = state.currentUser?.role
                if (role?.canManageInvitations == true) QuickNavRow("Invitations nominatives", "Recherche, filtres et ajout d’invités", Icons.Default.People, onNavigateToInvitations)
                if (role?.canManageTables == true) QuickNavRow("Plan de tables", "Occupation et répartition", Icons.Default.TableRestaurant, onNavigateToTables)
                if (role?.canViewStatistics == true) QuickNavRow("Statistiques avancées", "Tous les chiffres de votre événement", Icons.Default.Assessment, onNavigateToStatistics)
                QuickNavRow("Historique des passages", "Admissions et contrôles d’accès", Icons.Default.History, onNavigateToCheckIns)
                if (role?.canViewAudit == true) QuickNavRow("Journal d’audit et sécurité", "Traçabilité des scans et opérations", Icons.Default.Security, onNavigateToAudit)
            }
        }
    }
}

@Composable
private fun HeaderAction(onSettings: () -> Unit, onProfile: () -> Unit) {
    IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Paramètres", tint = CharcoalMuted) }
    IconButton(onClick = onProfile, modifier = Modifier.background(HappiGuestBrandSoft, CircleShape)) {
        Icon(Icons.Default.AccountCircle, "Profil", tint = HappiGuestBrand)
    }
}

@Composable
private fun KpiBox(title: String, value: String, subtitle: String, accent: Color, modifier: Modifier = Modifier) {
    FlatContainer(modifier = modifier, padding = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = CharcoalMuted)
            Text(value, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = accent)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
        }
    }
}

@Composable
private fun QuickNavRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    FlatContainer(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).background(HappiGuestBrandSoft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = HappiGuestBrand, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = HappiGuestInk)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
            }
            Icon(Icons.Default.ChevronRight, null, tint = CharcoalMuted, modifier = Modifier.size(20.dp))
        }
    }
}
