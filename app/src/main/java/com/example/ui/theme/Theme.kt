package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PrecisionDarkColorScheme = darkColorScheme(
    primary = ChromePlatinum,
    onPrimary = OnNeonInk,
    primaryContainer = SurfaceCardHighlight,
    onPrimaryContainer = TextPrimary,
    secondary = ChromeSilver,
    onSecondary = OnNeonInk,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimary,
    tertiary = ChromeMuted,
    onTertiary = OnNeonInk,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkBackgroundElevated,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceVariantDark,
    surfaceContainerHighest = SurfaceCardHighlight,
    outline = BorderDark,
    outlineVariant = BorderLight,
    error = MicroStatusError,
    onError = OnNeonInk
)

val KapiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun kapiSwitchColors(): SwitchColors = SwitchDefaults.colors(
    checkedThumbColor = OnNeonInk,
    checkedTrackColor = ChromePlatinum,
    checkedBorderColor = ChromePlatinum,
    uncheckedThumbColor = ChromeSilver,
    uncheckedTrackColor = SurfaceDarkElevated,
    uncheckedBorderColor = BorderLight,
    disabledCheckedThumbColor = SurfaceDark,
    disabledCheckedTrackColor = ChromeMuted,
    disabledUncheckedThumbColor = ChromeMuted,
    disabledUncheckedTrackColor = SurfaceDark
)

@Composable
fun KapiTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PrecisionDarkColorScheme,
        typography = Typography,
        shapes = KapiShapes,
        content = content
    )
}
