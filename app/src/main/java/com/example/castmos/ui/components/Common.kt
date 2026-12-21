package com.example.castmos.ui.components

import androidx.compose.foundation.background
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

/** Barre de progression arrondie (lecteur, reprise d'écoute). */
@Composable
fun ProgressLine(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    track: Color = CastmosColors.ProgressTrack,
    fill: Color = CastmosColors.Primary,
) {
    val shape = RoundedCornerShape(height / 2)
    Box(
        modifier
            .height(height)
            .clip(shape)
            .background(track),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .clip(shape)
                .background(fill),
        )
    }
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
            color = CastmosColors.TextPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        if (onSeeMore != null) SeeMoreButton(onClick = onSeeMore)
    }
}

@Composable
fun SeeMoreButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("See more", style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.Lavender)
        Icon(CastmosIcons.ArrowRight, contentDescription = null, tint = CastmosColors.Lavender, modifier = Modifier.size(width = 16.dp, height = 12.dp))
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
            color = CastmosColors.TextPrimary,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** Pastille « New » des nouveaux épisodes. */
@Composable
fun NewBadge(modifier: Modifier = Modifier) {
    Text(
        text = "New",
        style = CastmosType.Caption.copy(fontWeight = FontWeight.Bold),
        color = CastmosColors.Lavender,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CastmosColors.ButtonSecondary)
            .padding(horizontal = 10.dp, vertical = 1.dp),
    )
}

/** Fine ligne de séparation. */
@Composable
fun Divider(modifier: Modifier = Modifier, color: Color = CastmosColors.Divider) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color),
    )
}
