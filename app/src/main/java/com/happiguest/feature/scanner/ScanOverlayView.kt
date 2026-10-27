package com.happiguest.feature.scanner

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground

@Composable
fun ScanOverlayView(
    modifier: Modifier = Modifier,
    instructionText: String = "Cadrez le QR code de l'invitation dans le repère"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_laser")
    val laserPosition by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Semi-transparent cutout overlay
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(alpha = 0.99f) // Required for BlendMode.Clear
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val boxSize = (minOf(canvasWidth, canvasHeight) * 0.72f).coerceIn(240.dp.toPx(), 320.dp.toPx())

            val left = (canvasWidth - boxSize) / 2f
            val top = (canvasHeight - boxSize) / 2f - 40.dp.toPx()

            // Dark semi-transparent background
            drawRect(
                color = Color.Black.copy(alpha = 0.55f),
                size = size
            )

            // Transparent viewfinder window
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                blendMode = BlendMode.Clear
            )

            // Frame border
            drawRoundRect(
                color = IvoryBackground.copy(alpha = 0.4f),
                topLeft = Offset(left, top),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            // Corner brackets
            val cornerLength = 28.dp.toPx()
            val strokeW = 4.dp.toPx()
            val bracketColor = IvoryBackground

            // Top-left
            drawLine(
                color = bracketColor,
                start = Offset(left, top + cornerLength),
                end = Offset(left, top + 16.dp.toPx()),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = bracketColor,
                start = Offset(left + 16.dp.toPx(), top),
                end = Offset(left + cornerLength, top),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Top-right
            val right = left + boxSize
            drawLine(
                color = bracketColor,
                start = Offset(right, top + cornerLength),
                end = Offset(right, top + 16.dp.toPx()),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = bracketColor,
                start = Offset(right - 16.dp.toPx(), top),
                end = Offset(right - cornerLength, top),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Bottom-left
            val bottom = top + boxSize
            drawLine(
                color = bracketColor,
                start = Offset(left, bottom - cornerLength),
                end = Offset(left, bottom - 16.dp.toPx()),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = bracketColor,
                start = Offset(left + 16.dp.toPx(), bottom),
                end = Offset(left + cornerLength, bottom),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Bottom-right
            drawLine(
                color = bracketColor,
                start = Offset(right, bottom - cornerLength),
                end = Offset(right, bottom - 16.dp.toPx()),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = bracketColor,
                start = Offset(right - 16.dp.toPx(), bottom),
                end = Offset(right - cornerLength, bottom),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )

            // Animated Laser line inside the box
            val laserY = top + (boxSize * laserPosition)
            drawLine(
                color = IvoryBackground.copy(alpha = 0.85f),
                start = Offset(left + 16.dp.toPx(), laserY),
                end = Offset(right - 16.dp.toPx(), laserY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Instructions label below viewfinder
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 156.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = instructionText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = IvoryBackground,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
