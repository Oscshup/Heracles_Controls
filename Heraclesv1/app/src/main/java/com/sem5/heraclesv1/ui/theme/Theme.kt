package com.sem5.heraclesv1.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HeraclesColors = darkColorScheme(
    primary = Bronze,
    onPrimary = OnBronze,
    primaryContainer = BronzeContainer,
    onPrimaryContainer = OnBronzeContainer,
    secondary = Bronze,
    onSecondary = OnBronze,
    secondaryContainer = BronzeContainer,
    onSecondaryContainer = OnBronzeContainer,
    tertiary = BronzeLight,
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
    outlineVariant = OutlineVariantBlue,
    error = ErrorRose,
    onError = OnBronze,
    errorContainer = ErrorContainerNavy,
    onErrorContainer = ErrorRose,
    scrim = ScrimNavy,
)

// Radii: 8 charts · 12 icon tiles · 14 stat tiles · 16 buttons/rows/chips · 18 cards · 24 sheet
private val HeraclesShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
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
