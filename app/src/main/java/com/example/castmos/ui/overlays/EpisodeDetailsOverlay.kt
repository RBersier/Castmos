package com.example.castmos.ui.overlays

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.CloseButton
import com.example.castmos.ui.components.Divider
import com.example.castmos.ui.components.OverlayHeader
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.PrimaryButton
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.components.ToggleActionButton
import com.example.castmos.ui.components.panelPadding
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Détails d'un épisode : résumé, reprise de lecture, « aimer » l'épisode et son podcast. */
@Composable
fun EpisodeDetailsOverlay(vm: CastmosViewModel, episodeId: Int) {
    val episode = Catalog.episode(episodeId)
    val show = Catalog.show(episode.showId)
    val player = vm.player
    val started = player.hasStarted(episodeId) && player.remainingMinutes(episodeId) > 0

    OverlayPanel(title = "Episode details") {
        OverlayHeader("Episode details", trailing = { CloseButton(onClick = vm::closeOverlays) })

        Row(
            Modifier
                .panelPadding()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ShowCover(show, size = 64.dp, cornerRadius = 12.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(episode.title, style = CastmosType.Subtitle, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${show.title} · ${episode.durationMinutes} min",
                    style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
        Text(
            episode.summary ?: show.summary,
            style = CastmosType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .panelPadding()
                .padding(top = 16.dp),
        )
        PrimaryButton(
            text = if (started) "Resume episode" else "Play episode",
            leadingIcon = CastmosIcons.Play,
            onClick = {
                if (player.currentEpisodeId != episodeId) player.play(episodeId)
                else if (!player.isPlaying) player.togglePlayPause()
                vm.replaceOverlay(Overlay.NowPlaying)
            },
            modifier = Modifier
                .panelPadding()
                .padding(top = 20.dp)
                .fillMaxWidth(),
            trailing = {
                Text(
                    if (started) "${player.remainingMinutes(episodeId)} min left" else "${episode.durationMinutes} min",
                    style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            },
        )

        Divider(Modifier.panelPadding().padding(top = 18.dp))
        Text(
            "Episode actions",
            style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .panelPadding()
                .padding(top = 14.dp, bottom = 12.dp),
        )
        ToggleActionButton(
            label = "Like episode",
            selectedLabel = "Liked episode",
            selected = vm.library.isEpisodeLiked(episodeId),
            onClick = { vm.library.toggleEpisode(episodeId) },
            modifier = Modifier.panelPadding(),
        )

        Divider(Modifier.panelPadding().padding(top = 20.dp))
        Text(
            show.title,
            style = CastmosType.Subtitle,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .panelPadding()
                .padding(top = 18.dp),
        )
        Text(
            show.category,
            style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .panelPadding()
                .padding(top = 6.dp),
        )
        Text(
            show.summary,
            style = CastmosType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .panelPadding()
                .padding(top = 8.dp, bottom = 12.dp),
        )
        ToggleActionButton(
            label = "Like show",
            selectedLabel = "Liked show",
            selected = vm.library.isShowLiked(show.id),
            onClick = { vm.library.toggleShow(show.id) },
            modifier = Modifier.panelPadding(),
        )
    }
}
