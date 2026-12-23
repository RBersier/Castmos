package com.example.castmos.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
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
import com.example.castmos.navigation.Screen
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.Divider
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

        // --- Continue listening : 3 épisodes au maximum, la suite via « See more » ---
        val resume = Catalog.resumeListening
        SectionHeader(
            "Continue listening",
            onSeeMore = if (resume.size > HOME_RESUME_LIMIT) ({ vm.navigate(Screen.ContinueListening) }) else null,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            resume.take(HOME_RESUME_LIMIT).forEachIndexed { index, episodeId ->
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

        // --- New episodes : liste simple avec séparateurs (plus légère que des cartes) ---
        Spacer(Modifier.height(16.dp))
        SectionHeader("New episodes")
        Column {
            Catalog.dailyCast.forEachIndexed { index, entry ->
                val episode = Catalog.episode(entry.episodeId)
                if (index > 0) Divider(color = CastmosColors.CardBorder)
                EpisodeCard(
                    episode = episode,
                    show = Catalog.show(episode.showId),
                    isCurrentAndPlaying = isPlaying(episode.id),
                    onPlay = { playOrPause(episode.id) },
                    onOpen = { vm.openOverlay(Overlay.EpisodeDetails(episode.id)) },
                    framed = false,
                ) {
                    PublicationInfo(
                        text = "${entry.published} · ${episode.durationMinutes} min",
                        isNew = !player.hasStarted(episode.id),
                    )
                }
            }
        }

        // --- Recommended for you ---
        Spacer(Modifier.height(16.dp))
        SectionHeader("Recommended for you")
        Spacer(Modifier.height(8.dp))
        GridRows(items = Catalog.feed, columns = 2, spacing = 8.dp) { show, modifier ->
            FeedCard(show, onClick = { vm.openOverlay(Overlay.PodcastDetails(show.id)) }, modifier = modifier)
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Nombre d'épisodes « Continue listening » affichés sur l'accueil. */
private const val HOME_RESUME_LIMIT = 3

/** Liste complète « Continue listening » (ouverte par « See more » sur l'accueil). */
@Composable
fun ContinueListeningScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    val player = vm.player
    val resume = Catalog.resumeListening
    FullListScaffold(
        title = "Continue listening",
        count = if (resume.size == 1) "1 episode in progress" else "${resume.size} episodes in progress",
        onBack = { vm.back() },
        contentPadding = contentPadding,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            resume.forEach { episodeId ->
                val episode = Catalog.episode(episodeId)
                EpisodeCard(
                    episode = episode,
                    show = Catalog.show(episode.showId),
                    isCurrentAndPlaying = player.isPlaying && player.currentEpisodeId == episodeId,
                    onPlay = {
                        if (player.currentEpisodeId == episodeId) player.togglePlayPause() else player.play(episodeId)
                    },
                    onOpen = { vm.openOverlay(Overlay.EpisodeDetails(episodeId)) },
                ) {
                    ResumeProgress(player.fractionOf(episodeId), player.remainingMinutes(episodeId))
                }
            }
        }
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
                    .background(CastmosColors.LogoSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(CastmosIcons.Orbit, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("Castmos", style = CastmosType.Heading, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.semantics { heading() })
        }
        Canvas(
            Modifier
                .align(Alignment.CenterEnd)
                .size(width = 80.dp, height = 32.dp),
        ) {
            drawArc(
                color = CastmosColors.DecorArc,
                startAngle = 180f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(0f, size.height * 0.3f),
                size = Size(size.width * 1.1f, size.height * 1.4f),
                style = Stroke(1.dp.toPx()),
            )
            drawCircle(CastmosColors.DecorStar, radius = 1.5.dp.toPx(), center = Offset(size.width - 3.dp.toPx(), size.height * 0.5f))
        }
    }
}
