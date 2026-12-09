package com.example.castmos.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.dp

/**
 * Construit une icône à partir d'un tracé SVG exporté du prototype.
 * Une marge égale à la moitié de l'épaisseur du trait évite que les contours soient rognés.
 * Le tracé est dessiné en blanc : la couleur finale vient de la teinte de [androidx.compose.material3.Icon].
 */
internal fun castmosIcon(
    name: String,
    width: Float,
    height: Float,
    pathData: String,
    filled: Boolean,
    strokeWidth: Float,
): ImageVector {
    val pad = strokeWidth / 2f
    val viewportWidth = width + pad * 2
    val viewportHeight = height + pad * 2
    return ImageVector.Builder(
        name = name,
        defaultWidth = viewportWidth.dp,
        defaultHeight = viewportHeight.dp,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight,
    ).apply {
        group(translationX = pad, translationY = pad) {
            addPath(
                pathData = addPathNodes(pathData),
                fill = if (filled) SolidColor(Color.White) else null,
                stroke = if (strokeWidth > 0f) SolidColor(Color.White) else null,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
}
