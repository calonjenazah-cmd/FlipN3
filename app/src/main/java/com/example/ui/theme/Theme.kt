package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FlipDeckAmoledScheme = darkColorScheme(
    primary = JadeEmerald,
    onPrimary = OnJade,
    primaryContainer = JadeContainer,
    onPrimaryContainer = JadeEmerald,
    secondary = IceCyan,
    onSecondary = OnIceCyan,
    secondaryContainer = IceCyanContainer,
    onSecondaryContainer = IceCyan,
    tertiary = AmberWarm,
    error = CoralAlert,
    background = ObsidianTrueBlack,
    onBackground = TextPrimaryDark,
    surface = ObsidianTrueBlack,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianTrueBlack,
    surfaceContainerLow = ObsidianDeep,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle
)

private val FlipDeckSlateScheme = darkColorScheme(
    primary = JadeEmerald,
    onPrimary = OnJade,
    primaryContainer = JadeContainer,
    onPrimaryContainer = JadeEmerald,
    secondary = IceCyan,
    onSecondary = OnIceCyan,
    secondaryContainer = IceCyanContainer,
    onSecondaryContainer = IceCyan,
    tertiary = AmberWarm,
    error = CoralAlert,
    background = ObsidianDeep,
    onBackground = TextPrimaryDark,
    surface = ObsidianDeep,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle
)

val FlipDeckShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FlipDeckTheme(
    amoledTrueBlack: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (amoledTrueBlack) FlipDeckAmoledScheme else FlipDeckSlateScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FlipDeckTypography,
        shapes = FlipDeckShapes,
        content = content
    )
}
