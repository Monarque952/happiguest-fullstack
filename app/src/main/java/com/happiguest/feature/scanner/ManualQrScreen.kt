package com.happiguest.feature.scanner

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.InvitationTypeBadge
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SectionHeader
import com.happiguest.core.designsystem.component.StatusBadge
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.launch

@Composable
fun ManualQrScreen(
    invitationRepository: InvitationRepository,
    onQrSubmitted: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchInput by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Invitation>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Trigger search when query changes
    LaunchedEffect(searchInput) {
        val trimmed = searchInput.trim()
        if (trimmed.isEmpty()) {
            val all = invitationRepository.getInvitations().getOrDefault(emptyList())
            searchResults = all.take(10)
        } else {
            isSearching = true
            val results = invitationRepository.searchInvitations(searchInput).getOrDefault(emptyList())
            searchResults = results
            isSearching = false
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Recherche & Saisie manuelle",
                subtitle = "Contrôle d'accès sans scan caméra",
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
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Rechercher un invité ou saisir un code",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Saisissez un nom, prénom, numéro de table, téléphone ou collez le token QR exact.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = searchInput,
                            onValueChange = { searchInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_manual_search"),
                            placeholder = { Text("Nom, table, tél. ou QR...") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = CharcoalMuted
                                )
                            },
                            trailingIcon = {
                                if (searchInput.isNotBlank()) {
                                    IconButton(onClick = { searchInput = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Effacer",
                                            tint = CharcoalMuted
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                     if (searchInput.isNotBlank()) {
                                         onQrSubmitted(searchInput)
                                    }
                                }
                            )
                        )

                        if (searchInput.trim().isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            PrimaryButton(
                                 text = "Vérifier le code saisi",
                                 onClick = { onQrSubmitted(searchInput) },
                                icon = Icons.Default.QrCode,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "btn_submit_exact_qr"
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (searchInput.trim().isEmpty()) "Suggestions d'invitations" else "Résultats de recherche (${searchResults.size})",
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (searchResults.isEmpty()) {
                item {
                    FlatContainer {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Aucune invitation trouvée pour ce critère",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalMuted
                            )
                            if (searchInput.trim().isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                PrimaryButton(
                                    text = "Vérifier quand même ce QR",
                                     onClick = { onQrSubmitted(searchInput) },
                                    icon = Icons.Default.QrCode
                                )
                            }
                        }
                    }
                }
            } else {
                items(searchResults, key = { it.id }) { inv ->
                    ManualSearchResultItem(
                        invitation = inv,
                        onClick = { onQrSubmitted(inv.qrValue) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualSearchResultItem(
    invitation: Invitation,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(IvorySurface, shape)
            .border(BorderStroke(1.dp, BorderSubtle), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = invitation.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = invitation.computedStatus)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InvitationTypeBadge(type = invitation.type)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TableRestaurant,
                        contentDescription = null,
                        tint = DeepOlive,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = invitation.tableName,
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepOlive,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (invitation.guests.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = CharcoalMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = invitation.guests.joinToString(", ") { it.name },
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalMuted,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QR: ${invitation.qrValue.take(16)}...",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = CharcoalMuted
                )
                Text(
                    text = "Places: ${invitation.admittedCount}/${invitation.capacity}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepOlive
                )
            }
        }
    }
}
