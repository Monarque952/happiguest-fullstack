package com.happiguest.core.designsystem.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Flat layout primitive for the HappiGuest design system.
 *
 * This is intentionally not a card: it has no fill, elevation, border or
 * clipping. It only provides consistent spacing and an optional click target.
 */
@Composable
fun FlatContainer(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    padding: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    val surfaceModifier = Modifier
        .then(if (backgroundColor != Color.Transparent) Modifier.background(backgroundColor) else Modifier)
        .then(if (borderWidth > 0.dp) Modifier.border(BorderStroke(borderWidth, borderColor)) else Modifier)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(clickableModifier)
            .animateContentSize()
            .then(surfaceModifier)
            .padding(padding),
        content = content
    )
}
