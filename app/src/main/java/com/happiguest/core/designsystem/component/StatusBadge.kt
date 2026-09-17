package com.happiguest.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.theme.StatusActiveGreen
import com.happiguest.core.designsystem.theme.StatusActiveGreenBg
import com.happiguest.core.designsystem.theme.StatusActiveGreenBorder
import com.happiguest.core.designsystem.theme.StatusBlockedRed
import com.happiguest.core.designsystem.theme.StatusBlockedRedBg
import com.happiguest.core.designsystem.theme.StatusBlockedRedBorder
import com.happiguest.core.designsystem.theme.StatusCancelledRed
import com.happiguest.core.designsystem.theme.StatusCancelledRedBg
import com.happiguest.core.designsystem.theme.StatusCancelledRedBorder
import com.happiguest.core.designsystem.theme.StatusPartialOrange
import com.happiguest.core.designsystem.theme.StatusPartialOrangeBg
import com.happiguest.core.designsystem.theme.StatusPartialOrangeBorder
import com.happiguest.core.designsystem.theme.StatusUsedGray
import com.happiguest.core.designsystem.theme.StatusUsedGrayBg
import com.happiguest.core.designsystem.theme.StatusUsedGrayBorder
import com.happiguest.domain.model.InvitationStatus

@Composable
fun StatusBadge(
    status: InvitationStatus,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true
) {
    val (bgColor, textColor, borderColor, icon: ImageVector) = when (status) {
        InvitationStatus.ACTIVE -> Quadruple(
            StatusActiveGreenBg,
            StatusActiveGreen,
            StatusActiveGreenBorder,
            Icons.Default.CheckCircle
        )
        InvitationStatus.PARTIALLY_USED -> Quadruple(
            StatusPartialOrangeBg,
            StatusPartialOrange,
            StatusPartialOrangeBorder,
            Icons.Default.HourglassBottom
        )
        InvitationStatus.USED -> Quadruple(
            StatusUsedGrayBg,
            StatusUsedGray,
            StatusUsedGrayBorder,
            Icons.Default.DoneAll
        )
        InvitationStatus.BLOCKED -> Quadruple(
            StatusBlockedRedBg,
            StatusBlockedRed,
            StatusBlockedRedBorder,
            Icons.Default.Block
        )
        InvitationStatus.CANCELLED -> Quadruple(
            StatusCancelledRedBg,
            StatusCancelledRed,
            StatusCancelledRedBorder,
            Icons.Default.Cancel
        )
    }

    val shape = RoundedCornerShape(6.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgColor, shape)
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = status.label,
            color = textColor,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
