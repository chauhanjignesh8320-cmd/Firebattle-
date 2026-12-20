package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TeenPattiColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = TextOnGold,
    primaryContainer = RoyalGoldSoft,
    onPrimaryContainer = RoyalGoldBright,
    secondary = FeltEmeraldLight,
    onSecondary = TextOnFelt,
    secondaryContainer = FeltSurfaceElevated,
    onSecondaryContainer = TextOnFelt,
    tertiary = ActionEmerald,
    onTertiary = TextOnFelt,
    background = FeltDeepNight,
    onBackground = TextOnFelt,
    surface = FeltSurface,
    onSurface = TextOnFelt,
    surfaceVariant = FeltSurfaceElevated,
    onSurfaceVariant = TextOnFeltMuted,
    outline = FeltBorder,
    outlineVariant = FeltEmerald,
    error = ActionCrimson,
    onError = TextOnFelt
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
        colorScheme = TeenPattiColorScheme,
        typography = CoinPayTypography,
        shapes = CoinPayShapes,
        content = content
    )
}
