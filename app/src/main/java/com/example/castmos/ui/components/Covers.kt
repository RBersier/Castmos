package com.example.castmos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Show
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors

/**
 * Pochette d'un podcast : dégradé, halo orbital discret, étoile et pictogramme du podcast,
 * comme les illustrations de couverture du prototype.
 */
@Composable
fun ShowCover(
    show: Show,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = size * 0.17f,
) {
    val art = show.cover
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(listOf(art.top, art.bottom))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Halo orbital (ellipse débordante en haut à droite).
            drawOval(
                color = art.tint.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.35f, -h * 0.16f),
                size = Size(w * 0.85f, h * 1.07f),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(art.tint, radius = w * 0.022f, center = Offset(w * 0.76f, h * 0.21f))
            drawCircle(art.tint.copy(alpha = 0.68f), radius = w * 0.015f, center = Offset(w * 0.25f, h * 0.76f))
        }
        Icon(
            imageVector = art.glyph,
            contentDescription = null,
            tint = art.tint,
            modifier = Modifier.size(size * 0.40f),
        )
    }
}

/** Pochette neutre (signal audio) utilisée quand l'illustration n'est pas pertinente. */
@Composable
fun GenericCover(size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.2f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(CastmosColors.HighlightSurface)
            .border(1.dp, CastmosColors.CoverBorder, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(CastmosIcons.AudioSignal, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(size * 0.5f))
    }
}

/** Vignette carrée avec un pictogramme (lignes de résultats de recherche). */
@Composable
fun GlyphTile(
    glyph: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    background: Color = CastmosColors.ButtonSecondary,
    tint: Color = MaterialTheme.colorScheme.tertiary,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(glyph, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}
