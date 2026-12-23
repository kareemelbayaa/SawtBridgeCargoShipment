package com.tajalhowah.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BridgePrimaryDark,
    onPrimary = BridgeOnPrimaryDark,
    primaryContainer = BridgePrimaryContainerDark,
    onPrimaryContainer = BridgeOnPrimaryContainerDark,
    secondary = BridgeSecondaryDark,
    tertiary = BridgeTertiaryDark,
    onTertiary = Color(0xFF3E2200),
    background = BridgeBackgroundDark,
    onBackground = BridgeOnSurfaceDark,
    surface = BridgeSurfaceDark,
    onSurface = BridgeOnSurfaceDark,
    surfaceVariant = BridgeSurfaceVariantDark,
    onSurfaceVariant = BridgeOnSurfaceVariantDark,
    outlineVariant = BridgeSurfaceVariantDark,
    error = Color(0xFFFFB4AB),
)

private val LightColorScheme = lightColorScheme(
    primary = BridgePrimary,
    onPrimary = BridgeOnPrimary,
    primaryContainer = BridgePrimaryContainer,
    onPrimaryContainer = BridgeOnPrimaryContainer,
    secondary = BridgeSecondary,
    tertiary = BridgeTertiary,
    onTertiary = BridgeOnTertiary,
    background = BridgeBackground,
    onBackground = BridgeOnBackground,
    surface = BridgeSurface,
    onSurface = BridgeOnSurface,
    surfaceVariant = BridgeSurfaceVariant,
    onSurfaceVariant = BridgeOnSurfaceVariant,
    outlineVariant = BridgeSurfaceVariant,
    error = BridgeError,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
