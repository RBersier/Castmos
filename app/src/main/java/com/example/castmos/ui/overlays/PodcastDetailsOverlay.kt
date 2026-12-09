package com.example.castmos.ui.overlays

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.CloseButton
import com.example.castmos.ui.components.Divider
import com.example.castmos.ui.components.LikeButton
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.PlayButton
import com.example.castmos.ui.components.PlayButtonStyle
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Fiche d'un podcast recommandé (« Feed ») : description et dernier épisode. */
@Composable
fun PodcastDetailsOverlay(vm: CastmosViewModel, showId: String) {
    val show = Catalog.show(showId)
    val latest = Catalog.episodesOf(showId).first()
    val player = vm.player
    val latestPlaying = player.isPlaying && player.currentEpisodeId == latest.id

    OverlayPanel(title = show.title, background = Color(0xFF171321), border = Color(0xFF3C3154)) {
        Row(Modifier.padding(start = 20.dp, end = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Podcast",
                style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CastmosColors.Lavender,
                modifier = Modifier.weight(1f),
            )
            CloseButton(onClick = vm::closeOverlays)
        }
        Row(Modifier.padding(start = 20.dp, end = 16.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            ShowCover(show, size = 52.dp, cornerRadius = 8.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(show.title, style = CastmosType.Subtitle, color = CastmosColors.TextPrimary)
                Text(show.category, style = CastmosType.BodySmall.copy(fontWeight = FontWeight.Medium), color = CastmosColors.Lavender)
            }
            LikeButton(
                liked = vm.library.isShowLiked(showId),
                onClick = { vm.library.toggleShow(showId) },
                contentDescription = "Like ${show.title}",
            )
        }
        Text(
            show.summary,
            style = CastmosType.BodySmall,
            color = CastmosColors.TextMuted,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
        )
        Divider(Modifier.padding(horizontal = 20.dp).padding(top = 18.dp), color = Color(0xFF3C3154))
        Row(Modifier.padding(start = 20.dp, end = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Latest episode", style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.Lavender)
                Text(latest.title, style = CastmosType.Title, color = CastmosColors.TextPrimary, modifier = Modifier.padding(top = 6.dp))
                Text("${latest.durationMinutes} min", style = CastmosType.BodySmall, color = CastmosColors.TextMuted, modifier = Modifier.padding(top = 6.dp))
            }
            PlayButton(
                onClick = {
                    if (player.currentEpisodeId == latest.id) player.togglePlayPause() else player.play(latest.id)
                },
                contentDescription = if (latestPlaying) "Pause ${latest.title}" else "Play ${latest.title}",
                style = PlayButtonStyle.Primary,
                playing = latestPlaying,
            )
        }
    }
}
