package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SantasDeliveryColorScheme = lightColorScheme(
    primary = CherryRed,
    onPrimary = CreamyWhite,
    primaryContainer = BlushPink,
    onPrimaryContainer = DeepCherry,
    secondary = WarmGold,
    onSecondary = CocoaInk,
    secondaryContainer = SoftGold,
    onSecondaryContainer = CocoaInk,
    tertiary = SoftCherry,
    onTertiary = CreamyWhite,
    tertiaryContainer = PetalPink,
    onTertiaryContainer = CocoaInk,
    background = TwilightPlum,
    onBackground = CreamyWhite,
    surface = CreamyWhite,
    onSurface = CocoaInk,
    surfaceVariant = PetalPink,
    onSurfaceVariant = SoftCocoa,
    outline = RoseQuartz,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

@Composable
fun SantasDeliveryTheme(
    content: @Composable () -> Unit,
) {
    // Intentionally preserves our signature blush/cream/cherry/gold storybook palette
    // across all Android versions so the surprise world feels cohesive.
    MaterialTheme(
        colorScheme = SantasDeliveryColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
