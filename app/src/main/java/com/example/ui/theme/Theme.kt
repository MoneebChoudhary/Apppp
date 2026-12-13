package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BwpLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = SlateSecondary,
    onSecondary = SlateOnSecondary,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = SlateOnContainer,
    tertiary = AmberAlert,
    onTertiary = EmeraldOnPrimary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = CrimsonEmergency,
    onError = EmeraldOnPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonOnContainer,
    background = CivicBackground,
    onBackground = CivicTextPrimary,
    surface = CivicSurface,
    onSurface = CivicTextPrimary,
    surfaceVariant = CivicSurfaceVariant,
    onSurfaceVariant = CivicTextSecondary,
    outline = CivicOutline
)

private val BwpDarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDarkOnPrimary,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = EmeraldDarkOnContainer,
    secondary = SlateDarkSecondary,
    onSecondary = SlateDarkOnSecondary,
    secondaryContainer = SlateDarkContainer,
    onSecondaryContainer = SlateDarkOnContainer,
    tertiary = AmberAlert,
    tertiaryContainer = AmberOnContainer,
    onTertiaryContainer = AmberContainer,
    error = CrimsonEmergency,
    errorContainer = CrimsonOnContainer,
    onErrorContainer = CrimsonContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary
)

val BwpShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BwpSaafSheharTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BwpDarkColorScheme else BwpLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BwpTypography,
        shapes = BwpShapes,
        content = content
    )
}
