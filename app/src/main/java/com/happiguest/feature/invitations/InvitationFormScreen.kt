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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.NumericStepper
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.BorderStrong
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
import com.happiguest.domain.model.EventTable
import com.happiguest.domain.model.InvitationType

@Composable
fun InvitationFormScreen(
    invitationId: String?,
    initialQrValue: String? = null,
    viewModel: InvitationViewModel,
    onSaved: () -> Unit,
    onSaveAndScanNext: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val availableTables by viewModel.availableTables.collectAsStateWithLifecycle()
    val availableTablesError by viewModel.availableTablesError.collectAsStateWithLifecycle()

    var qrValue by remember { mutableStateOf(initialQrValue ?: "") }
    var displayName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(InvitationType.SINGLE) }
    var capacity by remember { mutableIntStateOf(1) }
    var selectedTableId by remember { mutableStateOf("") }
    var selectedTableName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var singleGuestId by remember { mutableStateOf<String?>(null) }
    var coupleGuestId1 by remember { mutableStateOf<String?>(null) }
    var coupleGuestId2 by remember { mutableStateOf<String?>(null) }

    // Couple specific guest names
    var coupleGuest1 by remember { mutableStateOf("") }
    var coupleGuest2 by remember { mutableStateOf("") }

    // Group specific guest names
    val groupGuestDrafts = remember { mutableStateListOf<GuestDraft>() }
    var newGuestInput by remember { mutableStateOf("") }

    var displayNameError by remember { mutableStateOf<String?>(null) }
    var qrError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var generalErrorMessage by remember { mutableStateOf<String?>(null) }
    val qrLocked = !invitationId.isNullOrBlank() || initialQrValue != null

    LaunchedEffect(invitationId) {
        if (!invitationId.isNullOrBlank()) {
            viewModel.loadInvitationDetail(invitationId)
        }
    }

    LaunchedEffect(detailState.invitation) {
        val existing = detailState.invitation
        if (existing != null && existing.id == invitationId) {
            qrValue = existing.qrValue
            displayName = existing.displayName
            selectedType = existing.type
            capacity = existing.capacity
            selectedTableId = existing.tableId
            selectedTableName = existing.tableName
            phone = existing.phone
            notes = existing.notes
            if (existing.type == InvitationType.COUPLE) {
                coupleGuestId1 = existing.guests.getOrNull(0)?.id
                coupleGuestId2 = existing.guests.getOrNull(1)?.id
                coupleGuest1 = existing.guests.getOrNull(0)?.name ?: existing.displayName
                coupleGuest2 = existing.guests.getOrNull(1)?.name ?: ""
            } else if (existing.type == InvitationType.GROUP) {
                groupGuestDrafts.clear()
                existing.guests.forEach { groupGuestDrafts.add(GuestDraft(it.id, it.name)) }
            } else {
                singleGuestId = existing.guests.firstOrNull()?.id
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (invitationId.isNullOrBlank()) "Nouvelle invitation" else "Modifier l'invitation",
                subtitle = if (invitationId.isNullOrBlank()) "Préparation & Encodage" else displayName,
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
            // QR Code Identifier Card
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "QR Code Physique (Jeton opaque)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Le QR code est l'identifiant physique imprimé sur le carton ou le badge.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (qrLocked) {
                            // Scanned QR is locked and shown clearly
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StatusActiveGreenBg)
                                    .border(BorderStroke(1.dp, StatusActiveGreenBorder), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = null,
                                        tint = StatusActiveGreen,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "QR scanné et associé",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusActiveGreen
                                        )
                                        Text(
                                            text = qrValue,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                            fontWeight = FontWeight.Bold,
                                            color = CharcoalText
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = qrValue,
                                onValueChange = {
                                    qrValue = it
                                    qrError = null
                                },
                                label = { Text("Code QR opaque (ex: I1.yCOwiaPXkVxm...)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_invitation_qr"),
                                singleLine = true,
                                isError = qrError != null,
                                supportingText = if (qrError != null) {
                                    { Text(qrError ?: "", color = MaterialTheme.colorScheme.error) }
                                } else null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DeepOlive,
                                    unfocusedBorderColor = BorderStrong,
                                    focusedContainerColor = IvorySurface,
                                    unfocusedContainerColor = IvorySurface
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }

            // General Info Card
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Informations Générales",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = {
                                displayName = it
                                displayNameError = null
                            },
                            label = { Text("Nom de l'invitation (ex: Landry & Winnie)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_invitation_name"),
                            singleLine = true,
                            isError = displayNameError != null,
                            supportingText = if (displayNameError != null) {
                                { Text(displayNameError ?: "", color = MaterialTheme.colorScheme.error) }
                            } else null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepOlive,
                                unfocusedBorderColor = BorderStrong,
                                focusedContainerColor = IvorySurface,
                                unfocusedContainerColor = IvorySurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Type d'invitation",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InvitationType.entries.forEach { type ->
                                val isSelected = selectedType == type
                                TypeSelectChip(
                                    label = type.label,
                                    isSelected = isSelected,
                                    onClick = {
                                        val previousType = selectedType
                                        selectedType = type
                                        capacity = when (type) {
                                            InvitationType.SINGLE -> 1
                                            InvitationType.COUPLE -> {
                                                if (previousType != InvitationType.COUPLE && capacity == 1) 2 else capacity.coerceAtLeast(1)
                                            }
                                            InvitationType.GROUP -> maxOf(capacity, 1)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // SINGLE is fixed at one place. COUPLE and GROUP remain configurable.
                        if (selectedType != InvitationType.SINGLE) {
                            Text(
                                text = "Nombre de places autorisées (${selectedType.label})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalText
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            NumericStepper(
                                value = capacity,
                                onValueChange = { capacity = it },
                                min = 1,
                                max = 30
                            )
                        } else {
                            Text(
                                text = "Capacité fixe : 1 place",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepOlive,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Guest Nominative Names Card (Requirement 4)
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = when (selectedType) {
                                InvitationType.SINGLE -> "Nom de l'invité principal"
                                InvitationType.COUPLE -> "Noms des deux conjoints / invités"
                                InvitationType.GROUP -> "Liste des invités du groupe (${groupGuestDrafts.size})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        when (selectedType) {
                            InvitationType.SINGLE -> {
                                Text(
                                    text = "Le nom d'affichage ci-dessus servira de nom pour l'invité unique.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalMuted
                                )
                            }
                            InvitationType.COUPLE -> {
                                OutlinedTextField(
                                    value = coupleGuest1,
                                    onValueChange = { coupleGuest1 = it },
                                    label = { Text("Nom du premier invité") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = DeepOlive,
                                        unfocusedBorderColor = BorderStrong,
                                        focusedContainerColor = IvorySurface,
                                        unfocusedContainerColor = IvorySurface
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = coupleGuest2,
                                    onValueChange = { coupleGuest2 = it },
                                    label = { Text("Nom du second invité") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = DeepOlive,
                                        unfocusedBorderColor = BorderStrong,
                                        focusedContainerColor = IvorySurface,
                                        unfocusedContainerColor = IvorySurface
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                            InvitationType.GROUP -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = newGuestInput,
                                        onValueChange = { newGuestInput = it },
                                        label = { Text("Ajouter un invité") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = DeepOlive,
                                            unfocusedBorderColor = BorderStrong,
                                            focusedContainerColor = IvorySurface,
                                            unfocusedContainerColor = IvorySurface
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            if (newGuestInput.trim().isNotEmpty()) {
                                                groupGuestDrafts.add(GuestDraft(name = newGuestInput.trim()))
                                                newGuestInput = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DeepOlive)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Ajouter",
                                            tint = IvoryBackground
                                        )
                                    }
                                }

                                if (groupGuestDrafts.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    groupGuestDrafts.forEachIndexed { index, draft ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${index + 1}. ${draft.name}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = CharcoalText
                                            )
                                            IconButton(
                                                onClick = { groupGuestDrafts.removeAt(index) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Supprimer",
                                                    tint = CharcoalMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Table Placement Card
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Attribution de la table",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Sélectionnez la table où ces invités prendront place.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalMuted
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        availableTablesError?.let { message ->
                            RetryableErrorMessage(
                                message = message,
                                onRetry = viewModel::loadTables,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            availableTables.forEach { table ->
                                val isSelected = selectedTableId == table.id
                                TableSelectItem(
                                    table = table,
                                    isSelected = isSelected,
                                    onClick = {
                                        if (isSelected) {
                                            selectedTableId = ""
                                            selectedTableName = ""
                                        } else {
                                            selectedTableId = table.id
                                            selectedTableName = table.name
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Contact & Notes
            item {
                FlatContainer {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Contact & Protocole",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Numéro de téléphone (facultatif)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_invitation_phone"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepOlive,
                                unfocusedBorderColor = BorderStrong,
                                focusedContainerColor = IvorySurface,
                                unfocusedContainerColor = IvorySurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes particulières / Consignes (facultatif)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_invitation_notes"),
                            singleLine = false,
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepOlive,
                                unfocusedBorderColor = BorderStrong,
                                focusedContainerColor = IvorySurface,
                                unfocusedContainerColor = IvorySurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            if (generalErrorMessage != null) {
                item {
                    Text(
                        text = generalErrorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Save Actions
            item {
                fun executeSave(onDone: () -> Unit) {
                    if (qrValue.isBlank()) {
                        qrError = "Le QR code est requis"
                        return
                    }
                    if (displayName.trim().isBlank()) {
                        displayNameError = "Le nom d'affichage est requis"
                        return
                    }

                    isSaving = true
                    generalErrorMessage = null

                    val compiledGuests = when (selectedType) {
                        InvitationType.SINGLE -> listOf(GuestDraft(singleGuestId, displayName))
                        InvitationType.COUPLE -> listOf(
                            GuestDraft(coupleGuestId1, coupleGuest1),
                            GuestDraft(coupleGuestId2, coupleGuest2)
                        )
                        InvitationType.GROUP -> groupGuestDrafts.toList().ifEmpty { listOf(GuestDraft(name = displayName)) }
                    }

                    viewModel.saveInvitation(
                        id = invitationId,
                        qrValue = qrValue,
                        displayName = displayName.trim(),
                        type = selectedType,
                        capacity = capacity,
                        tableId = selectedTableId,
                        tableName = selectedTableName,
                        phone = phone,
                        notes = notes,
                        guestDrafts = compiledGuests,
                        onSuccess = {
                            isSaving = false
                            onDone()
                        },
                        onError = { error ->
                            isSaving = false
                            generalErrorMessage = error
                        }
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (invitationId.isNullOrBlank()) {
                        PrimaryButton(
                            text = "Enregistrer et scanner la suivante",
                            onClick = { executeSave { onSaveAndScanNext() } },
                            icon = Icons.Default.QrCodeScanner,
                            loading = isSaving,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SecondaryButton(
                            text = "Enregistrer et terminer",
                            onClick = { executeSave { onSaved() } },
                            icon = Icons.Default.Check,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        PrimaryButton(
                            text = "Enregistrer les modifications",
                            onClick = { executeSave { onSaved() } },
                            icon = Icons.Default.Check,
                            loading = isSaving,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TypeSelectChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) DeepOlive else IvorySurfaceAlt, shape)
            .border(
                BorderStroke(
                    1.dp,
                    if (isSelected) DeepOlive else BorderSubtle
                ),
                shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) IvoryBackground else CharcoalText
        )
    }
}

@Composable
private fun TableSelectItem(
    table: EventTable,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) StatusActiveGreenBg else IvorySurface, shape)
            .border(
                BorderStroke(
                    1.dp,
                    if (isSelected) StatusActiveGreenBorder else BorderSubtle
                ),
                shape
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TableRestaurant,
                    contentDescription = null,
                    tint = if (isSelected) StatusActiveGreen else CharcoalMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = table.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = CharcoalText
                    )
                    Text(
                        text = "Capacité : ${table.capacity} places • ${table.assignedGuestsCount} assignés",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalMuted
                    )
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Sélectionné",
                    tint = StatusActiveGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
