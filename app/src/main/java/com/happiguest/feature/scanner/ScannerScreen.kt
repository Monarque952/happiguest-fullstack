package com.happiguest.feature.scanner

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.BrandWordmark
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.component.SecondaryButton
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt


@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel,
    canAccessPreparation: Boolean,
    onNavigateToDecision: (String) -> Unit,
    onNavigateToCreateInvitation: (String) -> Unit,
    onNavigateToEditInvitation: (String) -> Unit,
    onNavigateToManualInput: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val activity = context as? Activity
    val isPermanentlyDenied = remember(hasCameraPermission, permissionRequestedOnce) {
        !hasCameraPermission && permissionRequestedOnce && activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        permissionRequestedOnce = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is ScanNavigationEvent.NavigateToDecision -> {
                    onNavigateToDecision(event.qrValue)
                }
                is ScanNavigationEvent.NavigateToCreateInvitation -> {
                    onNavigateToCreateInvitation(event.qrValue)
                }
                is ScanNavigationEvent.NavigateToEditInvitation -> {
                    onNavigateToEditInvitation(event.invitationId)
                }
                is ScanNavigationEvent.ShowToast -> {}
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasCameraPermission) {
            CameraPreviewView(
                onQrCodeDetected = { qr ->
                    viewModel.onQrScanned(qr)
                },
                torchEnabled = uiState.torchEnabled,
                isScanningActive = uiState.isScanningActive
            )
            ScanOverlayView()

            // Header Overlay with Mode Switcher & Torch
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                BrandWordmark(inverted = true)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Scanner une invitation",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Présentez le QR code dans le viseur",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.82f),
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Mode Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScannerMode.entries.filter { it != ScannerMode.PREPARATION || canAccessPreparation }.forEach { mode ->
                        val isSelected = uiState.scannerMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) DeepOlive else Color.Transparent)
                                .clickable { viewModel.setScannerMode(mode) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) IvoryBackground else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Explanation Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (uiState.scannerMode == ScannerMode.PREPARATION)
                                Color(0xFF2A3B30).copy(alpha = 0.85f)
                            else
                                Color.Black.copy(alpha = 0.6f)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (uiState.scannerMode == ScannerMode.PREPARATION)
                            "Mode Préparation : Scan pour enregistrer des invitations en amont"
                        else
                            "Mode Contrôle : Scan pour valider l'accès le jour J",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Preparation Mode: Existing Invitation Banner
            if (uiState.scannerMode == ScannerMode.PREPARATION && uiState.preparationExistingInvitation != null) {
                val existing = uiState.preparationExistingInvitation!!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FlatContainer(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = IvorySurface
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "QR déjà enregistré",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = existing.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = DeepOlive
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${existing.type.label} • ${existing.tableName} • Capacité : ${existing.capacity}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalMuted
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            PrimaryButton(
                                text = "Modifier cette invitation",
                                onClick = {
                                    onNavigateToEditInvitation(existing.id)
                                    viewModel.resetForNextScan()
                                },
                                icon = Icons.Default.Edit,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SecondaryButton(
                                text = "Scanner la suivante",
                                onClick = { viewModel.resetForNextScan() },
                                icon = Icons.Default.QrCodeScanner,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Bottom Floating Controls
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 32.dp, start = 20.dp, end = 20.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Flash / Torch Button
                    IconButton(
                        onClick = { viewModel.toggleTorch() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("toggle_torch_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = if (uiState.torchEnabled) "Éteindre la torche" else "Allumer la torche",
                            tint = if (uiState.torchEnabled) Color(0xFFFFD54F) else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )

                    // Manual Entry Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onNavigateToManualInput() }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Keyboard,
                            contentDescription = "Saisie manuelle",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Saisie manuelle",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            // Permission Handling View (Initial / Denied / Permanently Denied)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(IvoryBackground)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(IvorySurfaceAlt),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Appareil photo",
                            tint = DeepOlive,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = if (isPermanentlyDenied) "Accès à la caméra bloqué" else "Autorisation caméra requise",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isPermanentlyDenied)
                            "La caméra a été refusée définitivement. Pour scanner les billets et cartons d'invitation, vous devez activer l'autorisation dans les paramètres système de votre appareil."
                        else
                            "HappiGuest utilise l'appareil photo uniquement pour scanner les QR codes lors de l'émargement et la préparation des invitations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    if (isPermanentlyDenied) {
                        PrimaryButton(
                            text = "Ouvrir les paramètres Android",
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            icon = Icons.Default.Settings,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        PrimaryButton(
                            text = "Autoriser la caméra",
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            icon = Icons.Default.CameraAlt,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SecondaryButton(
                        text = "Continuer avec la saisie manuelle",
                        onClick = onNavigateToManualInput,
                        icon = Icons.Default.Keyboard,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
