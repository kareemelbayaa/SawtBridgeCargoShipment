package com.tajalhowah.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.util.Locale

private val DarkColorScheme = darkColorScheme(
    primary = BridgePrimaryDark,
    onPrimary = BridgeOnPrimaryDark,
    primaryContainer = BridgePrimaryContainerDark,
    onPrimaryContainer = BridgeOnPrimaryContainerDark,
    secondary = BridgeSecondaryDark,
    onSecondary = BridgeOnSecondaryDark,
    secondaryContainer = BridgeSecondaryContainerDark,
    onSecondaryContainer = BridgeOnSecondaryContainerDark,
    tertiary = BridgeTertiaryDark,
    onTertiary = BridgeOnTertiaryDark,
    background = BridgeBackgroundDark,
    onBackground = BridgeOnSurfaceDark,
    surface = BridgeSurfaceDark,
    onSurface = BridgeOnSurfaceDark,
    surfaceContainerLowest = BridgeSurfaceContainerLowestDark,
    surfaceContainerLow = BridgeSurfaceContainerLowDark,
    surfaceContainer = BridgeSurfaceContainerDark,
    surfaceContainerHigh = BridgeSurfaceContainerHighDark,
    surfaceContainerHighest = BridgeSurfaceContainerHighestDark,
    surfaceVariant = BridgeSurfaceVariantDark,
    onSurfaceVariant = BridgeOnSurfaceVariantDark,
    outlineVariant = BridgeOutlineVariantDark,
    error = BridgeErrorDark,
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
    val isArabic = Locale.getDefault().language.lowercase(Locale.US) == "ar"
    val typography = if (isArabic) ArabicTypography else Typography
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content,
    )
}
