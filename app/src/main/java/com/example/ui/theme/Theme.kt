package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CoinPayLightColorScheme = lightColorScheme(
    primary = NaviPurple,
    onPrimary = Color.White,
    primaryContainer = NaviPurpleSoft,
    onPrimaryContainer = NaviPurple,
    secondary = NaviEmerald,
    onSecondary = Color.White,
    secondaryContainer = NaviEmeraldSoft,
    onSecondaryContainer = NaviEmeraldDark,
    tertiary = CoinGold,
    onTertiary = InkPrimary,
    tertiaryContainer = CoinGoldSoft,
    onTertiaryContainer = CoinGoldDeep,
    background = CanvasBg,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = OutlineMist,
    outlineVariant = OutlineMist,
    error = DangerRed,
    onError = Color.White
)

val CoinPayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CoinPayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CoinPayLightColorScheme,
        typography = CoinPayTypography,
        shapes = CoinPayShapes,
        content = content
    )
}
