package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OlymposDarkColorScheme = darkColorScheme(
    primary = OlympicGold,
    onPrimary = Obsidian,
    primaryContainer = OlympicGoldDim,
    onPrimaryContainer = Ivory,
    secondary = AgedBronze,
    onSecondary = Obsidian,
    secondaryContainer = AgedBronzeDim,
    onSecondaryContainer = Ivory,
    tertiary = SapphireSystem,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = Ivory,
    surface = DarkMarble,
    onSurface = Ivory,
    surfaceVariant = DarkMarbleElevated,
    onSurfaceVariant = MarbleMuted,
    outline = DarkMarbleBorder,
    outlineVariant = DarkMarbleBorder,
    error = PenaltyCrimson,
    onError = Ivory,
    errorContainer = PenaltyCrimsonDark,
    onErrorContainer = Ivory
)

val OlymposShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun OlymposTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OlymposDarkColorScheme,
        typography = OlymposTypography,
        shapes = OlymposShapes,
        content = content
    )
}
