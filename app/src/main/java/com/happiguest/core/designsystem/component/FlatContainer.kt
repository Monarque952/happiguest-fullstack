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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.BorderSubtle

/**
 * Quiet raised surface shared by detail panels, list rows and forms.
 */
@Composable
fun FlatContainer(
    modifier: Modifier = Modifier,
    backgroundColor: Color = IvorySurface,
    borderColor: Color = BorderSubtle,
    borderWidth: Dp = 1.dp,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    val surfaceModifier = Modifier
        .then(if (backgroundColor != Color.Transparent) Modifier.background(backgroundColor, shape) else Modifier)
        .then(if (borderWidth > 0.dp) Modifier.border(BorderStroke(borderWidth, borderColor), shape) else Modifier)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .then(surfaceModifier)
            .clip(shape)
            .then(clickableModifier)
            .padding(padding),
        content = content
    )
}
