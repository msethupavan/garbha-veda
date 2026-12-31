package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SageSecondary,
    onSecondary = OnSage,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = SaffronTertiary,
    onTertiary = OnSaffron,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = OnSaffronContainer,
    background = SandalwoodBg,
    onBackground = InkBrown,
    surface = SandalwoodSurface,
    onSurface = InkBrown,
    surfaceVariant = SandalwoodSurfaceVariant,
    onSurfaceVariant = MutedUmber,
    surfaceContainerLowest = SandalwoodCard,
    surfaceContainerLow = ColorTokens.CreamSurfaceLow,
    surfaceContainer = ColorTokens.CreamSurfaceMed,
    surfaceContainerHigh = SandalwoodSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = ColorTokens.SoftDivider,
    error = SoftError,
    onError = OnSoftError,
    errorContainer = SoftErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = NightTerracotta,
    onPrimary = NightOnTerracotta,
    primaryContainer = NightTerracottaContainer,
    onPrimaryContainer = TerracottaContainer,
    secondary = NightSage,
    onSecondary = OnSageContainer,
    secondaryContainer = NightSageContainer,
    onSecondaryContainer = SageContainer,
    tertiary = NightSaffron,
    onTertiary = OnSaffronContainer,
    tertiaryContainer = NightSaffronContainer,
    onTertiaryContainer = SaffronContainer,
    background = NightTempleBg,
    onBackground = NightText,
    surface = NightTempleSurface,
    onSurface = NightText,
    surfaceVariant = NightTempleSurfaceVariant,
    onSurfaceVariant = NightMutedText,
    // Any of these left out falls back to Material's cold blue-black
    surfaceDim = NightTempleBg,
    surfaceBright = NightContainerHighest,
    surfaceContainerLowest = NightCard,
    surfaceContainerLow = NightContainerLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightContainerHigh,
    surfaceContainerHighest = NightContainerHighest,
    outline = NightOutline,
    outlineVariant = NightDivider,
    error = SoftError,
    onError = OnSoftError
)

private object ColorTokens {
    val CreamSurfaceLow = androidx.compose.ui.graphics.Color(0xFFFAF2E7)
    val CreamSurfaceMed = androidx.compose.ui.graphics.Color(0xFFF6EBDD)
    val SoftDivider = androidx.compose.ui.graphics.Color(0xFFE7DACB)
}

val GarbhaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GarbhaVedaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use intentional warm eye-soothing palette instead of cold system wallpaper colors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = GarbhaShapes,
        content = content
    )
}
