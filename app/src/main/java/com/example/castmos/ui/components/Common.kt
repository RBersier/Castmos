package com.example.castmos.ui.components

import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Fond + contour d'une carte (le clip garde l'effet d'appui dans la forme). */
fun Modifier.cardSurface(
    background: Color,
    border: Color,
    shape: Shape,
    borderWidth: Dp = 1.dp,
): Modifier = this
    .clip(shape)
    .background(background, shape)
    .border(borderWidth, border, shape)

/**
 * Carte de l'application : `Card` Material 3 avec la couleur de fond, le contour et la forme
 * de Castmos. Cliquable si [onClick] est donné ([onClickLabel] est annoncé par TalkBack).
 */
@Composable
fun CastmosCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    background: Color = MaterialTheme.colorScheme.surface,
    border: Color = MaterialTheme.colorScheme.outlineVariant,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = background, contentColor = MaterialTheme.colorScheme.onSurface)
    val stroke = BorderStroke(1.dp, border)
    if (onClick == null) {
        Card(modifier = modifier, shape = shape, colors = colors, border = stroke, content = content)
    } else {
        val action = onClick
        Card(
            onClick = onClick,
            modifier = modifier.semantics { if (onClickLabel != null) onClick(label = onClickLabel) { action(); true } },
            shape = shape,
            colors = colors,
            border = stroke,
            content = content,
        )
    }
}

/** Barre de progression arrondie (lecteur, reprise d'écoute) : `LinearProgressIndicator` Material 3. */
@Composable
fun ProgressLine(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    track: Color = CastmosColors.ProgressTrack,
    fill: Color = MaterialTheme.colorScheme.primary,
) {
    LinearProgressIndicator(
        progress = { fraction.coerceIn(0f, 1f) },
        modifier = modifier.height(height),
        color = fill,
        trackColor = track,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

/** Titre de section (22 sp, gras) avec lien « See more » optionnel. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onSeeMore: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = CastmosType.Heading,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        if (onSeeMore != null) SeeMoreButton(onClick = onSeeMore)
    }
}

/** Lien « See more » des sections : `TextButton` Material 3. */
@Composable
fun SeeMoreButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        Text("See more", style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold))
        Spacer(Modifier.width(6.dp))
        Icon(CastmosIcons.ArrowRight, contentDescription = null, modifier = Modifier.size(width = 16.dp, height = 12.dp))
    }
}

/** En-tête des pages secondaires : flèche retour + grand titre. */
@Composable
fun PageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(
            icon = CastmosIcons.Back,
            contentDescription = "Back",
            onClick = onBack,
            iconSize = 16.dp,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            style = CastmosType.TitleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** Pastille « New » des nouveaux épisodes : `Badge` Material 3. */
@Composable
fun NewBadge(modifier: Modifier = Modifier) {
    Badge(
        modifier = modifier,
        containerColor = CastmosColors.ButtonSecondary,
        contentColor = MaterialTheme.colorScheme.tertiary,
    ) {
        Text(
            text = "New",
            style = CastmosType.Caption.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
        )
    }
}

/** Fine ligne de séparation : `HorizontalDivider` Material 3. */
@Composable
fun Divider(modifier: Modifier = Modifier, color: Color = CastmosColors.Divider) {
    HorizontalDivider(modifier.fillMaxWidth(), thickness = 1.dp, color = color)
}
