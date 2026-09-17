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
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalSubtext
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
import com.happiguest.domain.model.InvitationType

@Composable
fun InvitationTypeBadge(
    type: InvitationType,
    modifier: Modifier = Modifier
) {
    val (label, icon) = when (type) {
        InvitationType.SINGLE -> Pair("Single (1)", Icons.Default.Person)
        InvitationType.COUPLE -> Pair("Couple (2)", Icons.Default.People)
        InvitationType.GROUP -> Pair("Groupe", Icons.Default.Group)
    }

    val shape = RoundedCornerShape(6.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(IvorySurfaceAlt, shape)
            .border(BorderStroke(1.dp, BorderSubtle), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CharcoalSubtext,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = CharcoalSubtext,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
