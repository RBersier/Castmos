package com.example.castmos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/** Castmos n'existe qu'en thème sombre « Deep Space », comme dans le prototype. */
private val CastmosColorScheme = darkColorScheme(
    primary = CastmosColors.Primary,
    onPrimary = CastmosColors.OnPrimary,
    secondary = CastmosColors.Secondary,
    onSecondary = CastmosColors.TextPrimary,
    tertiary = CastmosColors.Lavender,
    background = CastmosColors.Canvas,
    onBackground = CastmosColors.TextPrimary,
    surface = CastmosColors.Surface,
    onSurface = CastmosColors.TextPrimary,
    surfaceVariant = CastmosColors.RaisedSurface,
    onSurfaceVariant = CastmosColors.TextSecondary,
    outline = CastmosColors.SurfaceBorder,
    error = CastmosColors.Error,
)

@Composable
fun CastmosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CastmosColorScheme,
        typography = Typography,
        content = content,
    )
}
