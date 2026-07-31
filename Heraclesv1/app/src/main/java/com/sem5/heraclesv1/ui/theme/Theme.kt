package com.sem5.heraclesv1.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Bronze-on-navy, dark only. Mirrors the design's darkColorScheme() handoff. */
private val HeraclesColors = darkColorScheme(
    primary = Bronze,
    onPrimary = OnBronze,
    primaryContainer = BronzeContainer,
    onPrimaryContainer = OnBronzeContainer,
    secondary = Bronze,
    onSecondary = OnBronze,
    secondaryContainer = BronzeContainer,
    onSecondaryContainer = OnBronzeContainer,
    tertiary = Bronze,
    onTertiary = OnBronze,
    background = NavyBackground,
    onBackground = OnNavy,
    surface = NavySurface,
    onSurface = OnNavy,
    surfaceVariant = NavyContainer,
    onSurfaceVariant = OnNavyVariant,
    surfaceContainerLowest = NavyBackground,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavyContainer,
    surfaceContainerHigh = NavyContainerHigh,
    surfaceContainerHighest = NavyContainerHigh,
    outline = OutlineBlue,
    outlineVariant = OutlineDim,
    error = ErrorRose,
    onError = OnBronze,
    errorContainer = ErrorContainerNavy,
    onErrorContainer = ErrorRose,
)

// Shape scale from the handoff: sm 12 · md 16 · lg 20 · full 999.
private val HeraclesShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HeraclesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HeraclesColors,
        typography = HeraclesTypography,
        shapes = HeraclesShapes,
        content = content,
    )
}
