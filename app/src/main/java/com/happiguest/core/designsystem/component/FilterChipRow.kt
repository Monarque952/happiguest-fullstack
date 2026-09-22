package com.happiguest.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface

@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T?) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    allLabel: String = "Tous"
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "Tous" item
        val isAllSelected = selectedItem == null
        FilterChipItem(
            label = allLabel,
            isSelected = isAllSelected,
            onClick = { onItemSelected(null) }
        )

        items.forEach { item ->
            val isSelected = selectedItem == item
            FilterChipItem(
                label = labelProvider(item),
                isSelected = isSelected,
                onClick = { onItemSelected(if (isSelected) null else item) }
            )
        }

        // Keeps the last chip fully reachable and makes horizontal scrolling
        // possible even when the final chip is close to the screen edge.
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val bgColor = if (isSelected) DeepOlive else IvorySurface
    val textColor = if (isSelected) IvoryBackground else CharcoalSubtext
    val borderColor = if (isSelected) DeepOlive else BorderSubtle

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bgColor, shape)
            .border(BorderStroke(1.dp, borderColor), shape)
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
