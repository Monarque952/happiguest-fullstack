package com.happiguest.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happiguest.R
import com.happiguest.core.designsystem.theme.HappiGuestInk
import com.happiguest.core.designsystem.theme.IvorySurface

/** The official circular mark shared with the launcher icon. */
@Composable
fun BrandWordmark(modifier: Modifier = Modifier, inverted: Boolean = false) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Image(painterResource(R.drawable.ic_launcher_legacy), null, Modifier.size(32.dp))
        Text("HappiGuest", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold,
            color = if (inverted) IvorySurface else HappiGuestInk)
    }
}
