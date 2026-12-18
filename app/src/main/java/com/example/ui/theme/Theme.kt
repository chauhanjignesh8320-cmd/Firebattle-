package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FireBattleDarkColorScheme = darkColorScheme(
    primary = FlameOrange,
    onPrimary = ObsidianBg,
    primaryContainer = FlameDark,
    onPrimaryContainer = TextPrimary,
    secondary = MoltenAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = ColorTokens.AmberContainer,
    onSecondaryContainer = FireCoinGold,
    tertiary = CyanPulse,
    onTertiary = ObsidianBg,
    tertiaryContainer = ColorTokens.CyanContainer,
    onTertiaryContainer = CyanPulse,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline,
    error = EmberRed,
    onError = TextPrimary
)

private object ColorTokens {
    val AmberContainer = androidx.compose.ui.graphics.Color(0xFF3A2800)
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF002F3A)
}

val FireBattleShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FireBattleTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FireBattleDarkColorScheme,
        typography = FireBattleTypography,
        shapes = FireBattleShapes,
        content = content
    )
}
