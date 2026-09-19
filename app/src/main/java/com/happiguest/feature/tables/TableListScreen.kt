package com.happiguest.feature.tables

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.component.AppTopBar
import com.happiguest.core.designsystem.component.EmptyState
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.RetryableErrorMessage
import com.happiguest.core.designsystem.component.SearchField
import com.happiguest.core.designsystem.theme.BordeauxAccent
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.domain.model.EventTable

@Composable
fun TableListScreen(
    viewModel: TableViewModel,
    onTableClick: (String) -> Unit,
    onCreateTableClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Plan de Table",
                subtitle = "${state.tables.size} table(s) enregistrée(s)"
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateTableClick,
                containerColor = DeepOlive,
                contentColor = IvoryBackground,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier.testTag("fab_create_table")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter une table",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        containerColor = IvoryBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvorySurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                SearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    placeholder = "Rechercher une table..."
                )
            }

            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

            if (state.isLoading) {
                LoadingState(message = "Chargement des tables...")
            } else if (state.errorMessage != null && state.tables.isEmpty()) {
                RetryableErrorMessage(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadTables)
            } else if (state.tables.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = "Aucune table trouvée",
                        message = "Aucune table ne correspond à votre recherche.",
                        icon = Icons.Default.TableRestaurant
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    state.errorMessage?.let { message ->
                        RetryableErrorMessage(message = message, onRetry = viewModel::loadTables)
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = state.tables,
                            key = { it.id }
                        ) { table ->
                            TableListItem(
                                table = table,
                                onClick = { onTableClick(table.id) }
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
fun TableListItem(
    table: EventTable,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(IvorySurface, shape)
            .border(BorderStroke(1.dp, BorderSubtle), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("table_item_${table.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BordeauxAccent.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableRestaurant,
                            contentDescription = null,
                            tint = BordeauxAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = table.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = CharcoalText
                        )
                        if (table.notes.isNotBlank()) {
                            Text(
                                text = table.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalMuted
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = CharcoalMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (table.capacity != null && table.capacity > 0) {
                Spacer(modifier = Modifier.height(14.dp))

                val progress = (table.assignedGuestsCount.toFloat() / table.capacity.toFloat()).coerceIn(0f, 1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Occupation : ${table.assignedGuestsCount} / ${table.capacity} places",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = CharcoalSubtext
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (progress >= 1f) BordeauxAccent else DeepOlive
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (progress >= 1f) BordeauxAccent else DeepOlive,
                    trackColor = IvorySurfaceAlt
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${table.invitationCount} groupe(s) d'invitation",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalMuted
                )
                Text(
                    text = "${table.assignedGuestsCount} invités assignés",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = CharcoalText
                )
            }
        }
    }
}
