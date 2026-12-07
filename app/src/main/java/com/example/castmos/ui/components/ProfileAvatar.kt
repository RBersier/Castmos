package com.example.castmos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Avatar « astronaute » du profil, redessiné d'après l'illustration du prototype
 * (coordonnées exprimées sur une grille de 80 × 80).
 */
@Composable
fun AstronautAvatar(modifier: Modifier = Modifier, size: Dp = 80.dp) {
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(Brush.verticalGradient(listOf(Color(0xFF533586), Color(0xFF23153E)))),
    ) {
        val u = this.size.width / 80f
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        fun s(w: Float, h: Float) = Size(w * u, h * u)

        // Anneaux orbitaux
        drawOval(Color(0xFF896CC0).copy(alpha = 0.76f), o(-10f, 8f), s(100f, 22f), style = Stroke(1f * u))
        drawOval(Color(0xFFD7AAF5).copy(alpha = 0.37f), o(-5f, 10f), s(90f, 22f), style = Stroke(0.75f * u))
        // Étoiles
        drawCircle(Color(0xFFF8FAFC), 1.6f * u, o(66f, 14f))
        drawCircle(Color(0xFFD7AAF5), 1.2f * u, o(12f, 22f))

        // Épaules et col de la combinaison
        val shoulders = Path().apply {
            moveTo(15f * u, 76f * u)
            cubicTo(16f * u, 64f * u, 26f * u, 57f * u, 40f * u, 57f * u)
            cubicTo(54f * u, 57f * u, 64f * u, 64f * u, 65f * u, 76f * u)
            close()
        }
        drawPath(shoulders, Color(0xFFA99BC8))
        drawPath(shoulders, Color(0xFFD7CDF3), style = Stroke(1f * u))
        drawRoundRect(Color(0xFFD5CBEB), o(26f, 57f), s(28f, 10f), CornerRadius(5f * u))
        drawLine(Color(0xFF7460A4), o(29f, 67f), o(51f, 67f), strokeWidth = 1f * u)

        // Casque
        drawRoundRect(Color(0xFFB2A0D6), o(16f, 36f), s(10f, 16f), CornerRadius(4f * u))
        drawRoundRect(Color(0xFF7D68AA), o(54f, 36f), s(10f, 16f), CornerRadius(4f * u))
        drawOval(Color(0xFFEEE5F8), o(20f, 20f), s(40f, 39f))
        drawOval(Color(0xFFC5B4E2), o(22f, 24f), s(37f, 34f))
        drawRoundRect(Color(0xFF17112B), o(23f, 28f), s(34f, 24f), CornerRadius(12f * u))
        drawRoundRect(Color(0xFFA69AE5), o(23f, 28f), s(34f, 24f), CornerRadius(12f * u), style = Stroke(1f * u))
        // Reflet de la visière et étoile reflétée
        drawOval(Color(0xFF745EAF), o(27f, 33f), s(18f, 9f))
        drawCircle(Color(0xFFFACC15), 2.2f * u, o(48.5f, 36.5f))
    }
}
