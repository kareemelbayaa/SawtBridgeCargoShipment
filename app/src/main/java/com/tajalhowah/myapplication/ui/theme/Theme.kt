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
    tertiaryContainer = BridgeTertiaryContainerDark,
    onTertiaryContainer = BridgeOnTertiaryContainerDark,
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
    errorContainer = BridgeErrorContainerDark,
    onErrorContainer = BridgeOnErrorContainerDark,
)

private val LightColorScheme = lightColorScheme(
    primary = BridgePrimary,
    onPrimary = BridgeOnPrimary,
    primaryContainer = BridgePrimaryContainer,
    onPrimaryContainer = BridgeOnPrimaryContainer,
    secondary = BridgeSecondary,
    onSecondary = BridgeOnPrimary,
    secondaryContainer = BridgeSurfaceVariant,
    onSecondaryContainer = BridgeOnBackground,
    tertiary = BridgeTertiary,
    onTertiary = BridgeOnTertiary,
    tertiaryContainer = BridgeTertiaryContainer,
    onTertiaryContainer = BridgeOnTertiaryContainer,
    background = BridgeBackground,
    onBackground = BridgeOnBackground,
    surface = BridgeSurface,
    onSurface = BridgeOnSurface,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5F6),
    surfaceContainer = Color(0xFFE6ECEE),
    surfaceContainerHigh = Color(0xFFDCE4E6),
    surfaceContainerHighest = Color(0xFFD2DCDE),
    surfaceVariant = BridgeSurfaceVariant,
    onSurfaceVariant = BridgeOnSurfaceVariant,
    outlineVariant = BridgeSurfaceVariant,
    error = BridgeError,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val isArabic = com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()
    val typography = if (isArabic) ArabicTypography else Typography
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content,
    )
}
