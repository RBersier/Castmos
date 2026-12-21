package com.example.castmos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.state.QueueScope
import com.example.castmos.ui.components.PageHeader
import com.example.castmos.ui.components.LikedEpisodeRow
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Liste des épisodes aimés, regroupés par podcast, avec lecture et suppression. */
@Composable
fun LikedEpisodesScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    val player = vm.player
    val episodes = vm.library.likedEpisodes
    // Regroupement par podcast, dans l'ordre du catalogue.
    val groups = episodes.groupBy { it.showId }

    fun playFromLiked(episodeId: Int) {
        if (player.currentEpisodeId == episodeId && player.scope == QueueScope.Liked) {
            player.togglePlayPause()
        } else {
            player.play(episodeId, QueueScope.Liked)
            vm.openOverlay(Overlay.NowPlaying)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 24.dp,
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            PageHeader(title = "Liked episodes", onBack = { vm.back() })
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    episodes.size.toString(),
                    style = CastmosType.Body.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    buildString {
                        append(if (episodes.size == 1) " episode saved" else " episodes saved")
                        if (groups.isNotEmpty()) append(" · ${groups.size} ${if (groups.size == 1) "show" else "shows"}")
                    },
                    style = CastmosType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (episodes.isEmpty()) {
            item { EmptyLibraryCard("No liked episodes yet", "Tap the heart in Now playing to save an episode.") }
        }
        groups.forEach { (showId, showEpisodes) ->
            val show = Catalog.show(showId)
            item(key = "header-$showId") {
                GroupHeader(
                    title = show.title,
                    count = if (showEpisodes.size == 1) "1 episode" else "${showEpisodes.size} episodes",
                    modifier = Modifier.animateItem(),
                )
            }
            items(showEpisodes, key = { it.id }) { episode ->
                LikedEpisodeRow(
                    episode = episode,
                    show = show,
                    isCurrentAndPlaying = player.isPlaying && player.currentEpisodeId == episode.id,
                    onPlay = { playFromLiked(episode.id) },
                    onOpen = { vm.openOverlay(Overlay.EpisodeDetails(episode.id)) },
                    onRemove = { vm.library.removeEpisode(episode.id) },
                    showTitleInMeta = false,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

/** En-tête d'un groupe de la bibliothèque (podcast ou thème) avec son nombre d'éléments. */
@Composable
fun GroupHeader(title: String, count: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 2.dp)
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = CastmosType.Subtitle, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(count, style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Carte d'état vide des pages de bibliothèque. */
@Composable
fun EmptyLibraryCard(title: String, hint: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .cardSurface(CastmosColors.OverlaySurface, CastmosColors.OverlayBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(title, style = CastmosType.Subtitle, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(12.dp))
        Text(hint, style = CastmosType.BodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
