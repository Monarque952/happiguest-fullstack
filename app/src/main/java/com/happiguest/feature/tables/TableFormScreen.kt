package com.happiguest.feature.tables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.FlatContainer
import com.happiguest.core.designsystem.component.NumericStepper
import com.happiguest.core.designsystem.component.PrimaryButton
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface

@Composable
fun TableFormScreen(
    tableId: String?,
    viewModel: TableViewModel,
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var capacity by remember { mutableIntStateOf(10) }
    var notes by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(tableId) {
        if (!tableId.isNullOrBlank()) {
            viewModel.loadTableDetail(tableId)
        }
    }

    LaunchedEffect(detailState.table) {
        val existing = detailState.table
        if (existing != null && existing.id == tableId) {
            name = existing.name
            capacity = existing.capacity ?: 10
            notes = existing.notes
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (tableId.isNullOrBlank()) "Nouvelle table" else "Modifier la table",
                subtitle = if (tableId.isNullOrBlank()) "Ajout au plan de salle" else name,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlatContainer {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Informations de la table",
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalText
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = { Text("Nom de la table (ex: Table 1 - VIP)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_table_name"),
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = if (nameError != null) {
                            { Text(nameError ?: "", color = MaterialTheme.colorScheme.error) }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepOlive,
                            unfocusedBorderColor = BorderStrong,
                            focusedContainerColor = IvorySurface,
                            unfocusedContainerColor = IvorySurface
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Capacité maximale de la table",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalSubtext
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NumericStepper(
                        value = capacity,
                        onValueChange = { capacity = it },
                        min = 1,
                        max = 50
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Emplacement ou consignes pour cette table") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_table_notes"),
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

            PrimaryButton(
                text = if (tableId.isNullOrBlank()) "Enregistrer la table" else "Mettre à jour la table",
                onClick = {
                    if (name.trim().isBlank()) {
                        nameError = "Le nom de la table est requis"
                        return@PrimaryButton
                    }
                    isSaving = true
                    viewModel.saveTable(
                        id = tableId,
                        name = name,
                        capacity = capacity,
                        notes = notes,
                        onSuccess = {
                            isSaving = false
                            onSaved()
                        },
                        onError = { isSaving = false }
                    )
                },
                icon = Icons.Default.Check,
                loading = isSaving,
                testTag = "btn_submit_table"
            )
        }
    }
}
