package com.example.castmos.ui.overlays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.CollectionKind
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.LikeButton
import com.example.castmos.ui.components.OverlayHeader
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.PanelRow
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

private val DetailBorder = CastmosColors.BorderMuted

/** Page d'un podcast : présentation, « aimer » et liste de ses épisodes. */
@Composable
fun ShowDetailOverlay(vm: CastmosViewModel, showId: String) {
    val show = Catalog.show(showId)
    val player = vm.player

    OverlayPanel(title = show.title, border = DetailBorder) {
        OverlayHeader(
            show.title,
            onBack = vm::popOverlay,
            trailing = {
                LikeButton(
                    liked = vm.library.isShowLiked(showId),
                    onClick = { vm.library.toggleShow(showId) },
                    contentDescription = "Like ${show.title}",
                )
            },
        )
        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            ShowCover(show, size = 64.dp, cornerRadius = 16.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Show", style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${show.category} · ${show.channel}",
                    style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            show.summary,
            style = CastmosType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        Text(
            "Episodes",
            style = CastmosType.Subtitle,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 16.dp, top = 22.dp, bottom = 8.dp),
        )
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Catalog.episodesOf(showId).forEach { episode ->
                val isCurrent = player.currentEpisodeId == episode.id
                PanelRow(
                    title = episode.title,
                    meta = if (isCurrent) "Now playing · ${episode.durationMinutes} min" else "${episode.durationMinutes} min",
                    onClick = {
                        if (!isCurrent) player.play(episode.id) else if (!player.isPlaying) player.togglePlayPause()
                        vm.closeOverlays()
                        vm.openOverlay(Overlay.NowPlaying)
                    },
                    onClickLabel = "Play",
                    leading = { ShowCover(show, size = 40.dp, cornerRadius = 8.dp) },
                    trailingIcon = CastmosIcons.PlaySmall,
                    trailingTint = MaterialTheme.colorScheme.primary,
                    highlighted = isCurrent,
                )
            }
        }
    }
}

/** Page d'une catégorie ou d'une chaîne : présentation et podcasts mis en avant. */
@Composable
fun CollectionDetailOverlay(vm: CastmosViewModel, name: String, kind: CollectionKind) {
    val (summary, shows) = when (kind) {
        CollectionKind.Category -> Catalog.categories.first { it.name == name }.summary to Catalog.showsInCategory(name)
        CollectionKind.Channel -> Catalog.channels.first { it.name == name }.summary to Catalog.showsOfChannel(name)
    }

    OverlayPanel(title = name, border = DetailBorder) {
        OverlayHeader(name, onBack = vm::popOverlay)
        Text(
            kind.label,
            style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp),
        )
        Text(
            summary,
            style = CastmosType.Title.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        )
        Text(
            "Featured shows",
            style = CastmosType.Subtitle,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 16.dp, top = 22.dp, bottom = 10.dp),
        )
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            shows.forEach { show ->
                PanelRow(
                    title = show.title,
                    meta = "${show.category} · Series",
                    onClick = { vm.openOverlay(Overlay.ShowDetail(show.id)) },
                    leading = { ShowCover(show, size = 40.dp, cornerRadius = 8.dp) },
                )
            }
        }
    }
}
