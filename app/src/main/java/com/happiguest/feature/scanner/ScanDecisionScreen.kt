package com.happiguest.feature.scanner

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.DangerButton
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.InvitationTypeBadge
import com.happiguest.core.designsystem.component.NumericStepper
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.component.StatusBadge
import com.happiguest.core.designsystem.component.TableBadge
import com.happiguest.core.designsystem.theme.BordeauxAccent
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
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
import com.happiguest.core.util.VibrationHelper
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.Guest
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.User

@Composable
fun ScanDecisionScreen(
    qrValue: String,
    viewModel: ScannerViewModel,
    currentUser: User?,
    onNextScan: () -> Unit,
    onCreateInvitation: (String) -> Unit,
    onManualSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val invitation = uiState.currentInvitation
    val checkInResult = uiState.checkInResult
    val displayedQr = if (currentUser?.role?.canViewFullQr == true) qrValue else {
        if (qrValue.length > 12) "${qrValue.take(6)}...${qrValue.takeLast(4)}" else "••••••••"
    }
    var refusalReasonInput by remember { mutableStateOf("") }
    var showRefusalForm by remember { mutableStateOf(false) }
    var refusalErrorMessage by remember { mutableStateOf<String?>(null) }

    // Haptic feedback on initial result inspection
    LaunchedEffect(invitation, checkInResult) {
        if (checkInResult is CheckInResult.Success) {
            VibrationHelper.vibrateSuccess(context)
        } else if (invitation == null) {
            VibrationHelper.vibrateError(context)
        } else {
            when {
                invitation.status == InvitationStatus.BLOCKED ||
                invitation.status == InvitationStatus.CANCELLED ||
                invitation.isFullyUsed -> VibrationHelper.vibrateError(context)
                invitation.admittedCount > 0 -> VibrationHelper.vibrateWarning(context)
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Résultat du Scan",
                subtitle = "Vérification en temps réel",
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
            // SUCCESSFUL CHECK-IN SCREEN
            if (checkInResult is CheckInResult.Success) {
                item {
                    DecisionSuccessBanner(
                        result = checkInResult,
                        onNextScan = onNextScan
                    )
                }
            } else if (invitation != null) {
                // DECISION SCREEN FOR EXISTING INVITATION
                item {
                    InvitationHeaderCard(invitation = invitation)
                }

                // Status banner based on usability
                item {
                    when {
                        invitation.status == InvitationStatus.BLOCKED -> {
                            StatusBanner(
                                title = "INVITATION BLOQUÉE",
                                message = "Cette invitation est suspendue. Orientation requise vers le superviseur.",
                                isError = true
                            )
                        }
                        invitation.status == InvitationStatus.CANCELLED -> {
                            StatusBanner(
                                title = "INVITATION ANNULÉE",
                                message = "Cette invitation a été annulée. Entrée non autorisée.",
                                isError = true
                            )
                        }
                        invitation.isFullyUsed -> {
                            StatusBanner(
                                title = "INVITATION DÉJÀ UTILISÉE",
                                message = "Toutes les places (${invitation.capacity}/${invitation.capacity}) ont déjà été admises.",
                                isError = true
                            )
                        }
                        invitation.admittedCount > 0 -> {
                            StatusBanner(
                                title = "INVITATION PARTIELLE",
                                message = "${invitation.admittedCount} personne(s) déjà entrée(s). Il reste ${invitation.remainingCount} place(s) disponible(s).",
                                isWarning = true
                            )
                        }
                        else -> {
                            StatusBanner(
                                title = "INVITATION VALIDE",
                                message = "Prêt pour admission (${invitation.capacity} place(s) allouée(s)).",
                                isSuccess = true
                            )
                        }
                    }
                }

                // Table direction card (high operational value)
                item {
                    TableDirectionCard(
                        tableName = invitation.tableName,
                        displayName = invitation.displayName
                    )
                }

                // Associated Guests List (Requirement 5)
                if (invitation.guests.isNotEmpty()) {
                    item {
                        GuestsListCard(guests = invitation.guests)
                    }
                }

                // ADMISSION STEPPER (If can admit)
                if (invitation.canAdmitGuests) {
                    item {
                        FlatContainer {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(
                                    text = "Nombre de personnes à admettre",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalText
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Places restantes : ${invitation.remainingCount} sur ${invitation.capacity}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalMuted
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                NumericStepper(
                                    value = uiState.selectedCountToAdmit,
                                    onValueChange = { viewModel.updateCountToAdmit(it) },
                                    min = 1,
                                    max = invitation.remainingCount,
                                    enabled = !uiState.isProcessing
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                PrimaryButton(
                                    text = "Valider l'entrée (${uiState.selectedCountToAdmit} pers.)",
                                    onClick = {
                                        viewModel.confirmAdmission { }
                                    },
                                    icon = Icons.Default.Check,
                                    loading = uiState.isProcessing,
                                    testTag = "btn_confirm_checkin",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Refusal / Incident Action Section
                item {
                    if (!showRefusalForm) {
                        SecondaryButton(
                            text = "Refuser ou signaler un incident",
                            onClick = { showRefusalForm = true },
                            icon = Icons.Default.ReportProblem,
                            enabled = !uiState.isProcessing,
                            testTag = "btn_open_refusal_form",
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        FlatContainer {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(
                                    text = "Signaler un refus d'accès",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusBlockedRed
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = refusalReasonInput,
                                    onValueChange = {
                                        refusalReasonInput = it
                                        refusalErrorMessage = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_refusal_reason"),
                                    placeholder = { Text("Motif du refus ou incident constaté...") },
                                     singleLine = false,
                                     maxLines = 3
                                 )

                                refusalErrorMessage?.let { message ->
                                    Text(
                                        text = message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SecondaryButton(
                                        text = "Annuler",
                                        onClick = { showRefusalForm = false },
                                        modifier = Modifier.weight(1f)
                                    )
                                    DangerButton(
                                        text = "Enregistrer refus",
                                        onClick = {
                                            viewModel.recordRefusal(
                                                reason = refusalReasonInput.ifBlank { "Refus opérateur" },
                                                onCompleted = { onNextScan() },
                                                onError = { refusalErrorMessage = it }
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        testTag = "btn_confirm_refusal"
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val lookupError = checkInResult?.takeUnless { it is CheckInResult.UnknownInvitation }
                if (lookupError != null) {
                    item {
                        StatusBanner(
                            title = when (lookupError) {
                                is CheckInResult.NetworkError -> "SERVEUR INDISPONIBLE"
                                is CheckInResult.Unauthorized -> "AUTHENTIFICATION REQUISE"
                                else -> "ERREUR DE VÉRIFICATION"
                            },
                            message = when (lookupError) {
                                is CheckInResult.NetworkError -> lookupError.message
                                is CheckInResult.Unauthorized -> lookupError.message
                                is CheckInResult.ServerError -> lookupError.message
                                is CheckInResult.Error -> lookupError.message
                                else -> "Impossible de vérifier le QR code."
                            },
                            isError = true
                        )
                    }
                    item {
                        SecondaryButton(
                            text = "Réessayer le scan",
                            onClick = onNextScan,
                            icon = Icons.Default.QrCodeScanner,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    // UNKNOWN QR CODE STATE
                    item {
                        StatusBanner(
                            title = "QR CODE INCONNU",
                            message = "Le QR code scanné ne correspond à aucune invitation enregistrée dans la base de données.",
                            isError = true
                        )
                    }

                    item {
                        FlatContainer {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Valeur exacte scannée :",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = displayedQr,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalText,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // If user is Admin or Supervisor -> Offer to register this invitation immediately (Requirement 7)
                                val canRegister = currentUser?.role?.canCreateInvitation == true
                                if (canRegister) {
                                    PrimaryButton(
                                        text = "Créer cette invitation avec ce QR",
                                        onClick = { onCreateInvitation(qrValue) },
                                        icon = Icons.Default.Add,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                SecondaryButton(
                                    text = "Rechercher manuellement l'invité",
                                    onClick = onManualSearch,
                                    icon = Icons.Default.Search,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                DangerButton(
                                    text = "Enregistrer la tentative invalide",
                                    onClick = {
                                        viewModel.recordRefusal(
                                            reason = "QR inconnu: ${displayedQr}",
                                            onCompleted = onNextScan,
                                            onError = { refusalErrorMessage = it }
                                        )
                                    },
                                    testTag = "btn_record_unknown_qr",
                                    modifier = Modifier.fillMaxWidth()
                                )

                                refusalErrorMessage?.let { message ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Always present Next Scan button
            if (checkInResult !is CheckInResult.Success) {
                item {
                    SecondaryButton(
                        text = "Scanner le carton suivant",
                        onClick = onNextScan,
                        icon = Icons.Default.QrCodeScanner,
                        testTag = "btn_next_scan",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun InvitationHeaderCard(invitation: Invitation) {
    FlatContainer {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InvitationTypeBadge(type = invitation.type)
                StatusBadge(status = invitation.computedStatus)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = invitation.displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )

            if (invitation.phone.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = CharcoalMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = invitation.phone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatPill(label = "Capacité", value = "${invitation.capacity}")
                StatPill(label = "Admis", value = "${invitation.admittedCount}")
                StatPill(label = "Restant", value = "${invitation.remainingCount}")
            }
        }
    }
}

@Composable
private fun GuestsListCard(guests: List<Guest>) {
    FlatContainer {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = "Invités rattachés (${guests.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepOlive
            )
            Spacer(modifier = Modifier.height(8.dp))
            guests.forEachIndexed { index, guest ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = DeepOlive,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${index + 1}. ${guest.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = CharcoalText
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String) {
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

@Composable
private fun TableDirectionCard(tableName: String, displayName: String) {
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(IvorySurfaceAlt, shape)
            .border(BorderStroke(1.dp, BorderStrong), shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(BordeauxAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TableRestaurant,
                    contentDescription = null,
                    tint = IvoryBackground,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PLACEMENT À TABLE",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = BordeauxAccent
                )
                Text(
                    text = if (tableName.isBlank()) "Aucune table assignée" else tableName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalText
                )
                Text(
                    text = "Indiquez cette table à $displayName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalMuted
                )
            }
        }
    }
}

@Composable
private fun StatusBanner(
    title: String,
    message: String,
    isSuccess: Boolean = false,
    isWarning: Boolean = false,
    isError: Boolean = false
) {
    val (bgColor, borderColor, textColor, icon) = when {
        isSuccess -> Quadruple(StatusActiveGreenBg, StatusActiveGreenBorder, StatusActiveGreen, Icons.Default.CheckCircle)
        isWarning -> Quadruple(StatusPartialOrangeBg, StatusPartialOrangeBorder, StatusPartialOrange, Icons.Default.Info)
        else -> Quadruple(StatusBlockedRedBg, StatusBlockedRedBorder, StatusBlockedRed, Icons.Default.Block)
    }

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor, shape)
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalText
                )
            }
        }
    }
}

@Composable
private fun DecisionSuccessBanner(
    result: CheckInResult.Success,
    onNextScan: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(StatusActiveGreenBg, shape)
                .border(BorderStroke(2.dp, StatusActiveGreenBorder), shape)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(StatusActiveGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = IvoryBackground,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "ENTRÉE VALIDÉE !",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = StatusActiveGreen,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${result.checkIn.countAdmitted} personne(s) admise(s) pour ${result.updatedInvitation.displayName}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                TableBadge(tableName = result.updatedInvitation.tableName)
            }
        }

        PrimaryButton(
            text = "Scanner le carton suivant",
            onClick = onNextScan,
            icon = Icons.Default.QrCodeScanner,
            testTag = "btn_success_next_scan",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
