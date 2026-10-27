package com.happiguest.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.theme.*

/** Insets belong to AppNavHost, including on nested screens. */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    backIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val compact = LocalConfiguration.current.screenHeightDp < 480
    Column(modifier.fillMaxWidth().background(IvoryBackground).padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick, modifier = Modifier.testTag("top_bar_back_button"),
                    colors = IconButtonDefaults.iconButtonColors(containerColor = HappiGuestBrandSoft, contentColor = HappiGuestBrand)) {
                    Icon(backIcon, "Retour", Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
            }
            if (!compact) BrandWordmark(Modifier.weight(1f))
            else Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        if (!compact) {
            Spacer(Modifier.height(18.dp))
            Text(title, style = MaterialTheme.typography.headlineLarge, color = HappiGuestInk)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = CharcoalMuted)
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
