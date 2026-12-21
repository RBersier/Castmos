package com.example.castmos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Episode
import com.example.castmos.data.Show
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/**
 * Carte mise en avant de « Continue listening » : mêmes dimensions que [EpisodeCard] ;
 * l'emphase vient du fond plus clair, de la progression jaune et du bouton lecture jaune.
 */
@Composable
fun ResumeFeaturedCard(
    episode: Episode,
    show: Show,
    remainingMinutes: Int,
    progress: Float,
    isCurrentAndPlaying: Boolean,
    onPlay: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF291D3E), Color(0xFF1B132B))))
            .cardSurface(Color.Transparent, Color(0xFF433459), shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 72.dp)
                .clickable(role = Role.Button, onClickLabel = "Open episode details", onClick = onOpenDetails)
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShowCover(show, size = 48.dp, cornerRadius = 8.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(show.title, style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.Lavender, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    episode.title,
                    style = CastmosType.Body.copy(fontWeight = FontWeight.Bold),
                    color = CastmosColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ResumeProgress(progress, remainingMinutes, fill = CastmosColors.Primary, track = Color(0xFF695781))
            }
        }
        PlayButton(
            onClick = onPlay,
            contentDescription = if (isCurrentAndPlaying) "Pause ${episode.title}" else "Resume ${episode.title}",
            style = PlayButtonStyle.Primary,
            playing = isCurrentAndPlaying,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

/**
 * Carte compacte d'un épisode (72 dp) : reprise d'écoute ou « New episodes ».
 * [bottomContent] affiche soit la progression, soit la date de publication.
 * Avec [framed] à false, la carte n'a ni fond ni contour (ligne de liste simple).
 */
@Composable
fun EpisodeCard(
    episode: Episode,
    show: Show,
    isCurrentAndPlaying: Boolean,
    onPlay: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
    bottomContent: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .then(if (framed) Modifier.cardSurface(CastmosColors.CardDark, CastmosColors.CardBorder, shape) else Modifier.clip(shape)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 72.dp)
                .clickable(role = Role.Button, onClickLabel = "Open episode details", onClick = onOpen)
                .padding(start = if (framed) 12.dp else 0.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShowCover(show, size = 48.dp, cornerRadius = 8.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(show.title, style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.Lavender, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    episode.title,
                    style = CastmosType.Body.copy(fontWeight = FontWeight.Bold),
                    color = CastmosColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                bottomContent()
            }
        }
        PlayButton(
            onClick = onPlay,
            contentDescription = if (isCurrentAndPlaying) "Pause ${episode.title}" else "Play ${episode.title}",
            playing = isCurrentAndPlaying,
            modifier = Modifier.padding(start = 12.dp, end = if (framed) 12.dp else 0.dp),
        )
    }
}

/** Ligne de progression « 27 min left » des cartes compactes. */
@Composable
fun ResumeProgress(
    progress: Float,
    remainingMinutes: Int,
    fill: Color = CastmosColors.Lavender,
    track: Color = Color(0xFF6A597D),
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ProgressLine(
            progress,
            Modifier
                .weight(1f)
                .padding(end = 8.dp),
            height = 3.dp,
            track = track,
            fill = fill,
        )
        Text(
            "$remainingMinutes min left",
            style = CastmosType.Caption.copy(fontWeight = FontWeight.SemiBold),
            color = CastmosColors.TextSecondary,
        )
    }
}

/** Ligne « Today · 42 min » + badge « New » des épisodes récents. */
@Composable
fun PublicationInfo(text: String, isNew: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text, style = CastmosType.Label, color = CastmosColors.TextSecondary)
        if (isNew) NewBadge()
    }
}

/** Ligne de la page « Liked episodes ». */
@Composable
fun LikedEpisodeRow(
    episode: Episode,
    show: Show,
    isCurrentAndPlaying: Boolean,
    onPlay: () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    showTitleInMeta: Boolean = true,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .cardSurface(CastmosColors.Surface, Color(0xFF433354), shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(role = Role.Button, onClickLabel = "Open episode details", onClick = onOpen)
                .padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShowCover(show, size = 44.dp, cornerRadius = 8.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    episode.title,
                    style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
                    color = CastmosColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (showTitleInMeta) "${show.title} · ${episode.durationMinutes} min" else "${episode.durationMinutes} min",
                    style = CastmosType.Label,
                    color = CastmosColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            "Remove",
            style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
            color = CastmosColors.Lavender,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClickLabel = "Remove ${episode.title} from liked episodes", onClick = onRemove)
                .padding(horizontal = 8.dp, vertical = 14.dp),
        )
        RoundIconButton(
            icon = if (isCurrentAndPlaying) CastmosIcons.Pause else CastmosIcons.Play,
            contentDescription = if (isCurrentAndPlaying) "Pause ${episode.title}" else "Play ${episode.title}",
            onClick = onPlay,
            circleSize = 44.dp,
            iconSize = 14.dp,
            background = Color(0xFF2C203F),
            border = Color(0xFF604875),
            tint = CastmosColors.Lavender,
            modifier = Modifier.padding(end = 8.dp),
        )
    }
}

/**
 * Ligne de liste dans un panneau (résultats, épisodes d'un podcast, file « Up next »…) :
 * vignette, titre, métadonnée et icône de fin.
 */
@Composable
fun PanelRow(
    title: String,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = CastmosIcons.ArrowRight,
    trailingTint: Color = CastmosColors.Lavender,
    highlighted: Boolean = false,
    onClickLabel: String? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .cardSurface(
                background = if (highlighted) Color(0xFF30203E) else CastmosColors.Surface,
                border = if (highlighted) Color(0xFF604768) else Color(0xFF473759),
                shape = shape,
            )
            .clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
                color = CastmosColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(meta, style = CastmosType.Label, color = CastmosColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailingIcon != null) {
            Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                Icon(trailingIcon, null, tint = trailingTint, modifier = Modifier.size(14.dp))
            }
        }
    }
}
