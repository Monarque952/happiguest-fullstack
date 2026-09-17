package com.happiguest.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.theme.BorderStrong
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.CharcoalText
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt

@Composable
fun NumericStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    min: Int = 1,
    max: Int = 10,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(IvorySurface, shape)
            .border(BorderStroke(1.dp, BorderStrong), shape),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Minus button
        val canDecrease = enabled && value > min
        Box(
            modifier = Modifier
                .width(54.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                .background(if (canDecrease) IvorySurfaceAlt else IvorySurface)
                .clickable(enabled = canDecrease) { onValueChange(value - 1) }
                .testTag("stepper_decrement"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Diminuer",
                tint = if (canDecrease) DeepOlive else CharcoalMuted,
                modifier = Modifier.size(22.dp)
            )
        }

        // Value text
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = CharcoalText,
                modifier = Modifier.testTag("stepper_value")
            )
        }

        // Plus button
        val canIncrease = enabled && value < max
        Box(
            modifier = Modifier
                .width(54.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                .background(if (canIncrease) IvorySurfaceAlt else IvorySurface)
                .clickable(enabled = canIncrease) { onValueChange(value + 1) }
                .testTag("stepper_increment"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Augmenter",
                tint = if (canIncrease) DeepOlive else CharcoalMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
