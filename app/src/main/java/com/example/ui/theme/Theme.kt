package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FireEdgeXColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = ObsidianBg,
    primaryContainer = AmberGoldDeep.copy(alpha = 0.24f),
    onPrimaryContainer = AmberGoldBright,
    secondary = ObsidianCardElevated,
    onSecondary = TextPrimary,
    secondaryContainer = ObsidianCard,
    onSecondaryContainer = TextSecondary,
    tertiary = CrimsonAccent,
    onTertiary = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder.copy(alpha = 0.5f),
    error = DangerRed,
    onError = TextPrimary
)

val FireEdgeXShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun FireEdgeXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FireEdgeXColorScheme,
        typography = FireEdgeXTypography,
        shapes = FireEdgeXShapes,
        content = content
    )
}
