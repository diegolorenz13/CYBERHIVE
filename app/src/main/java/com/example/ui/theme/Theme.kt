package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CyberHiveLightColorScheme = lightColorScheme(
    primary = CyberTealPrimary,
    onPrimary = SurfaceLight,
    primaryContainer = CyberTealContainer,
    onPrimaryContainer = OnCyberTealContainer,
    secondary = HoneyGold,
    onSecondary = TextPrimary,
    secondaryContainer = HoneyGoldContainer,
    onSecondaryContainer = OnHoneyGoldContainer,
    tertiary = CyberTealDark,
    onTertiary = SurfaceLight,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight
)

private val CyberHiveDarkColorScheme = darkColorScheme(
    primary = CyberTealPrimary,
    onPrimary = SurfaceLight,
    primaryContainer = OnCyberTealContainer,
    onPrimaryContainer = CyberTealContainer,
    secondary = HoneyGold,
    onSecondary = TextPrimary,
    secondaryContainer = OnHoneyGoldContainer,
    onSecondaryContainer = HoneyGoldContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary
)

@Composable
fun CyberHiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CyberHiveDarkColorScheme else CyberHiveLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CyberHiveTypography,
        content = content
    )
}
