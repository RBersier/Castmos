package com.example.castmos.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.state.QueueScope
import com.example.castmos.ui.components.PageHeader
import com.example.castmos.ui.components.LikedEpisodeRow
import com.example.castmos.ui.components.PrimaryButton
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Liste des épisodes aimés, avec « Play all » et suppression. */
@Composable
fun LikedEpisodesScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    val player = vm.player
    val episodes = vm.library.likedEpisodes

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
                    color = CastmosColors.Primary,
                )
                Text(
                    if (episodes.size == 1) " episode saved" else " episodes saved",
                    style = CastmosType.Body,
                    color = CastmosColors.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                if (episodes.isNotEmpty()) {
                    PrimaryButton(
                        text = "Play all",
                        onClick = { playFromLiked(episodes.first().id) },
                        leadingIcon = CastmosIcons.Play,
                        height = 40.dp,
                    )
                }
            }
        }
        if (episodes.isEmpty()) {
            item { EmptyLibraryCard("No liked episodes yet", "Tap the heart in Now playing to save an episode.") }
        }
        items(episodes, key = { it.id }) { episode ->
            LikedEpisodeRow(
                episode = episode,
                show = Catalog.show(episode.showId),
                isCurrentAndPlaying = player.isPlaying && player.currentEpisodeId == episode.id,
                onPlay = { playFromLiked(episode.id) },
                onOpen = { vm.openOverlay(Overlay.EpisodeDetails(episode.id)) },
                onRemove = { vm.library.removeEpisode(episode.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

/** Carte d'état vide des pages de bibliothèque. */
@Composable
fun EmptyLibraryCard(title: String, hint: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .cardSurface(Color(0xFF181224), Color(0xFF433354), RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(title, style = CastmosType.Subtitle, color = CastmosColors.TextPrimary)
        Spacer(Modifier.height(12.dp))
        Text(hint, style = CastmosType.BodySmall, color = CastmosColors.TextSecondary)
    }
}
