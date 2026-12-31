package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorAlphaOutline = CockpitBorder.copy(alpha = 0.65f)

private val RailBharatColorScheme = darkColorScheme(
    primary = SignalAmber,
    onPrimary = ObsidianBg,
    primaryContainer = SignalAmberDim,
    onPrimaryContainer = ChalkWhite,
    secondary = OheCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = OheCyanDim,
    onSecondaryContainer = ChalkWhite,
    tertiary = AspectGreen,
    onTertiary = ObsidianBg,
    tertiaryContainer = AspectGreenDim,
    onTertiaryContainer = ChalkWhite,
    error = RajdhaniCrimson,
    onError = ChalkWhite,
    errorContainer = RajdhaniCrimsonDark,
    onErrorContainer = ChalkWhite,
    background = ObsidianBg,
    onBackground = ChalkWhite,
    surface = SlateSurface,
    onSurface = ChalkWhite,
    surfaceVariant = CockpitPanel,
    onSurfaceVariant = SteelMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = CockpitPanel,
    surfaceContainerHigh = CockpitPanelElevated,
    surfaceContainerHighest = CockpitBorder,
    outline = CockpitBorder,
    outlineVariant = ColorAlphaOutline,
)

val RailBharatShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RailBharatColorScheme,
        typography = Typography,
        shapes = RailBharatShapes,
        content = content,
    )
}
