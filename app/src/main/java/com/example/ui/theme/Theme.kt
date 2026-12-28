package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FruityColorScheme = lightColorScheme(
    primary = BerryPink,
    onPrimary = CandyWhite,
    primaryContainer = BerryPinkLight,
    onPrimaryContainer = CocoaText,
    secondary = SunlitGold,
    onSecondary = CocoaText,
    secondaryContainer = SunlitGoldLight,
    onSecondaryContainer = CocoaText,
    tertiary = EmeraldMint,
    onTertiary = CandyWhite,
    tertiaryContainer = EmeraldMintLight,
    onTertiaryContainer = DeepCanopy,
    background = CreamSurface,
    onBackground = CocoaText,
    surface = CreamSurface,
    onSurface = CocoaText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = CocoaTextMuted,
    error = BerryPinkDark,
    onError = CandyWhite,
    outline = BoardFrameBorder
)

val FruityShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FruityCrashTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FruityColorScheme,
        typography = FruityTypography,
        shapes = FruityShapes,
        content = content
    )
}
