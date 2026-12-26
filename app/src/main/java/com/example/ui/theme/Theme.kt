package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LumenDarkColorScheme = darkColorScheme(
    primary = ArcticCyan,
    onPrimary = ObsidianBase,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = ElectricSky,
    secondary = SilkIndigo,
    onSecondary = ObsidianBase,
    secondaryContainer = DeepIndigoContainer,
    onSecondaryContainer = SnowText,
    tertiary = WarmAmber,
    onTertiary = ObsidianBase,
    tertiaryContainer = SoftAmberContainer,
    onTertiaryContainer = WarmAmber,
    background = ObsidianBase,
    onBackground = SnowText,
    surface = MidnightCanvas,
    onSurface = SnowText,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = ObsidianBase,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = GlassSurface,
    surfaceContainerHigh = GlassSurfaceElevated,
    surfaceContainerHighest = GlassSurfaceHighlight,
    outline = HairlineBorder,
    outlineVariant = GlassSurfaceHighlight,
    error = CoralAlert,
    onError = ObsidianBase,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert,
)

private val LumenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LumenTvTheme(
    content: @Composable () -> Unit,
) {
    // Living-room TV browser uses a purposeful cinema-dark palette consistently.
    MaterialTheme(
        colorScheme = LumenDarkColorScheme,
        typography = LumenTypography,
        shapes = LumenShapes,
        content = content,
    )
}
