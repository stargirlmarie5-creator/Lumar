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
    primary = BerryLavenderPrimary,
    onPrimary = OnPrimaryWhite,
    primaryContainer = LilacPrimaryContainer,
    onPrimaryContainer = DeepPlumOnPrimaryContainer,
    secondary = RosyBlushSecondary,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = PetalPinkSecondaryContainer,
    onSecondaryContainer = DeepRoseOnSecondaryContainer,
    tertiary = HoneyPeachTertiary,
    onTertiary = OnTertiaryWhite,
    tertiaryContainer = WarmApricotContainer,
    onTertiaryContainer = DeepCocoaOnTertiaryContainer,
    background = CreamBackground,
    onBackground = PlumOnSurface,
    surface = IvorySurface,
    onSurface = PlumOnSurface,
    surfaceVariant = SoftMauveSurfaceVariant,
    onSurfaceVariant = CocoaOnSurfaceVariant,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = SoftMauveSurfaceVariant,
    surfaceContainerHigh = LavenderSurfaceHigh,
    outline = SubtleOutline,
    outlineVariant = SoftOutlineVariant,
    error = SoftError,
    errorContainer = SoftErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightLilacPrimary,
    onPrimary = DarkPlumOnPrimary,
    primaryContainer = RoyalPlumContainer,
    onPrimaryContainer = SoftLilacOnPrimaryContainer,
    secondary = PastelRoseSecondary,
    onSecondary = DarkRoseOnSecondary,
    secondaryContainer = PlumRoseContainer,
    onSecondaryContainer = BlushOnSecondaryContainer,
    tertiary = WarmHoneyTertiary,
    onTertiary = DarkHoneyOnTertiary,
    tertiaryContainer = ToastedPeachContainer,
    onTertiaryContainer = CreamOnTertiaryContainer,
    background = TwilightBackground,
    onBackground = MoonlightOnSurface,
    surface = TwilightSurface,
    onSurface = MoonlightOnSurface,
    surfaceVariant = TwilightSurfaceVariant,
    onSurfaceVariant = SoftLilacOnSurfaceVariant,
    surfaceContainerLowest = TwilightBackground,
    surfaceContainerLow = TwilightSurface,
    surfaceContainer = TwilightSurfaceHigh,
    surfaceContainerHigh = TwilightSurfaceVariant,
    outline = TwilightOutline,
    outlineVariant = TwilightOutlineVariant,
)

val MoritaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MoritaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MoritaTypography,
        shapes = MoritaShapes,
        content = content,
    )
}
