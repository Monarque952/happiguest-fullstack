package com.happiguest.feature.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SecondaryButton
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
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Lock
import com.happiguest.domain.model.UserRole
import com.happiguest.feature.auth.AuthViewModel

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    onManageUsers: (() -> Unit)? = null,
    onChangePassword: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val user = uiState.currentUser

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Mon Profil",
                subtitle = "Session & Habilitations",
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
            // User Card
            item {
                FlatContainer {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(DeepOlive),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (user?.role) {
                                    UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                    UserRole.SUPERVISOR -> Icons.Default.SupervisorAccount
                                    else -> Icons.Default.Badge
                                },
                                contentDescription = null,
                                tint = IvoryBackground,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = user?.displayName ?: "Opérateur",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Text(
                            text = "@${user?.username ?: "agent"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(StatusActiveGreenBg)
                                .border(BorderStroke(1.dp, StatusActiveGreenBorder), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "RÔLE : ${user?.role?.label ?: "AGENT"}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = StatusActiveGreen
                            )
                        }
                    }
                }
            }

            // Permissions Matrix
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Droits d'accès et permissions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val role = user?.role ?: UserRole.AGENT

                        PermissionItem(
                            title = "Contrôle d'accès & Scan billets",
                            allowed = true,
                            note = "Tous les rôles ont accès au scanner"
                        )
                        PermissionItem(
                            title = "Recherche manuelle & Validation émargement",
                            allowed = true,
                            note = "Recherche par nom, table ou QR"
                        )
                        PermissionItem(
                            title = "Création & Édition d'invitations",
                            allowed = role.canCreateInvitation,
                            note = if (role.canCreateInvitation) "Autorisé" else "Réservé Superviseur & Admin"
                        )
                        PermissionItem(
                            title = "Blocage / Déblocage d'invitations",
                            allowed = role.canBlockInvitation,
                            note = if (role.canBlockInvitation) "Autorisé" else "Réservé Superviseur & Admin"
                        )
                        PermissionItem(
                            title = "Configuration des tables & Salles",
                            allowed = role.canManageTables,
                            note = if (role.canManageTables) "Autorisé" else "Réservé Administrateur"
                        )
                        PermissionItem(
                            title = "Export des données & Réinitialisation",
                            allowed = role.canAccessPreparation,
                            note = if (role.canAccessPreparation) "Autorisé" else "Réservé Administrateur"
                        )
                    }
                }
            }

            // Current Event Context
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = DeepOlive,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Événement en cours",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Mariage Landry & Winnie",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepOlive
                        )
                        Text(
                            text = "Vendredi 25 Septembre 2026 • 18h00",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )
                        Text(
                            text = "Salle de fête Esglono, Avenue Lubudi",
                            style = MaterialTheme.typography.bodySmall,
                            color = CharcoalMuted
                        )
                    }
                }
            }

            // Session Logout
            item {
                if (onChangePassword != null) {
                    SecondaryButton(
                        text = "Modifier le mot de passe",
                        onClick = onChangePassword,
                        icon = Icons.Default.Lock,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (onManageUsers != null) {
                    SecondaryButton(
                        text = "Gérer les utilisateurs",
                        onClick = onManageUsers,
                        icon = Icons.Default.ManageAccounts,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                DangerButton(
                    text = "Se déconnecter",
                    onClick = {
                        authViewModel.logout(onLogout)
                    },
                    icon = Icons.AutoMirrored.Filled.Logout,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PermissionItem(
    title: String,
    allowed: Boolean,
    note: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (allowed) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            tint = if (allowed) StatusActiveGreen else StatusBlockedRed,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = CharcoalText
            )
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalMuted
            )
        }
    }
}
