package com.example.castmos.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.EpisodeCard
import com.example.castmos.ui.components.FeedCard
import com.example.castmos.ui.components.GridRows
import com.example.castmos.ui.components.PublicationInfo
import com.example.castmos.ui.components.ResumeFeaturedCard
import com.example.castmos.ui.components.ResumeProgress
import com.example.castmos.ui.components.SectionHeader
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Accueil : reprise d'écoute, épisodes récents (« Daily Cast ») et recommandations (« Feed »). */
@Composable
fun HomeScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    val player = vm.player

    /** Lecture / pause d'un épisode de la liste (pause si c'est l'épisode en cours). */
    fun playOrPause(episodeId: Int) {
        if (player.currentEpisodeId == episodeId) player.togglePlayPause() else player.play(episodeId)
    }

    fun isPlaying(episodeId: Int) = player.isPlaying && player.currentEpisodeId == episodeId

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 24.dp),
    ) {
        BrandHeader()
        Spacer(Modifier.height(13.dp))

        // --- Resume Listening ---
        SectionHeader("Resume Listening")
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Catalog.resumeListening.forEachIndexed { index, episodeId ->
                val episode = Catalog.episode(episodeId)
                val show = Catalog.show(episode.showId)
                if (index == 0) {
                    ResumeFeaturedCard(
                        episode = episode,
                        show = show,
                        remainingMinutes = player.remainingMinutes(episodeId),
                        progress = player.fractionOf(episodeId),
                        isCurrentAndPlaying = isPlaying(episodeId),
                        onPlay = { playOrPause(episodeId) },
                        onOpenDetails = { vm.openOverlay(Overlay.EpisodeDetails(episodeId)) },
                    )
                } else {
                    EpisodeCard(
                        episode = episode,
                        show = show,
                        isCurrentAndPlaying = isPlaying(episodeId),
                        onPlay = { playOrPause(episodeId) },
                        onOpen = { vm.openOverlay(Overlay.EpisodeDetails(episodeId)) },
                    ) {
                        ResumeProgress(player.fractionOf(episodeId), player.remainingMinutes(episodeId))
                    }
                }
            }
        }

        // --- Daily Cast ---
        Spacer(Modifier.height(16.dp))
        SectionHeader("Daily Cast")
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Catalog.dailyCast.forEach { entry ->
                val episode = Catalog.episode(entry.episodeId)
                EpisodeCard(
                    episode = episode,
                    show = Catalog.show(episode.showId),
                    isCurrentAndPlaying = isPlaying(episode.id),
                    onPlay = { playOrPause(episode.id) },
                    onOpen = { vm.openOverlay(Overlay.EpisodeDetails(episode.id)) },
                ) {
                    PublicationInfo(
                        text = "${entry.published} · ${episode.durationMinutes} min",
                        isNew = !player.hasStarted(episode.id),
                    )
                }
            }
        }

        // --- Feed ---
        Spacer(Modifier.height(32.dp))
        Text("Feed", style = CastmosType.Heading, color = CastmosColors.TextPrimary, modifier = Modifier.semantics { heading() })
        Text("Based on your science and tech listens", style = CastmosType.BodySmall, color = CastmosColors.TextSecondary)
        Spacer(Modifier.height(8.dp))
        GridRows(items = Catalog.feed, columns = 2, spacing = 8.dp) { show, modifier ->
            FeedCard(show, onClick = { vm.openOverlay(Overlay.PodcastDetails(show.id)) }, modifier = modifier)
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Logo Castmos et décor orbital de l'en-tête. */
@Composable
private fun BrandHeader() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF251A37)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(CastmosIcons.Orbit, contentDescription = null, tint = CastmosColors.Lavender, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("Castmos", style = CastmosType.Heading, color = CastmosColors.TextPrimary, modifier = Modifier.semantics { heading() })
        }
        Canvas(
            Modifier
                .align(Alignment.CenterEnd)
                .size(width = 80.dp, height = 32.dp),
        ) {
            drawArc(
                color = Color(0xFF523A70),
                startAngle = 180f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(0f, size.height * 0.3f),
                size = Size(size.width * 1.1f, size.height * 1.4f),
                style = Stroke(1.dp.toPx()),
            )
            drawCircle(Color(0xFF9A67DD), radius = 1.5.dp.toPx(), center = Offset(size.width - 3.dp.toPx(), size.height * 0.5f))
        }
    }
}
