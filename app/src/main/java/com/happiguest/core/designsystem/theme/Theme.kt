package com.happiguest.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = HappiGuestBrand,
    onPrimary = IvoryBackground,
    primaryContainer = HappiGuestBrandSoft,
    onPrimaryContainer = HappiGuestBrandStrong,
    secondary = HappiGuestInk,
    onSecondary = IvoryBackground,
    secondaryContainer = HappiGuestBrandSoft,
    onSecondaryContainer = HappiGuestInk,
    background = IvoryBackground,
    onBackground = CharcoalText,
    surface = IvorySurface,
    onSurface = CharcoalText,
    surfaceVariant = IvorySurfaceAlt,
    onSurfaceVariant = CharcoalSubtext,
    outline = BorderStrong,
    outlineVariant = BorderSubtle,
    error = StatusBlockedRed,
    onError = IvorySurface
)

@Suppress("DEPRECATION")
@Composable
fun HappiGuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Fixed brand colors: device wallpaper must not change operational semantics.
    val colorScheme = LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
