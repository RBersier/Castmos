package com.example.castmos.ui.overlays

import androidx.compose.animation.AnimatedContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.theme.CastmosColors

/**
 * Affiche le panneau au sommet de la pile, centré sur un voile sombre.
 * Un appui sur le voile ferme tous les panneaux.
 */
@Composable
fun OverlayHost(vm: CastmosViewModel) {
    val top = vm.overlays.lastOrNull()

    AnimatedVisibility(visible = top != null, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Close",
                    onClick = vm::closeOverlays,
                ),
        )
    }

    AnimatedContent(
        targetState = top,
        transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.96f)) },
        label = "overlay",
        modifier = Modifier.fillMaxSize(),
    ) { overlay ->
        if (overlay == null) return@AnimatedContent
        Box(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Les appuis dans le panneau ne doivent pas atteindre le voile.
            Box(Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})) {
                OverlayContent(vm, overlay)
            }
        }
    }
}

@Composable
private fun OverlayContent(vm: CastmosViewModel, overlay: Overlay) {
    when (overlay) {
        Overlay.NowPlaying -> NowPlayingOverlay(vm)
        is Overlay.EpisodeDetails -> EpisodeDetailsOverlay(vm, overlay.episodeId)
        is Overlay.PodcastDetails -> PodcastDetailsOverlay(vm, overlay.showId)
        Overlay.SearchFocus -> SearchFocusOverlay(vm)
        is Overlay.SearchResults -> SearchResultsOverlay(vm, overlay.query, overlay.scope)
        is Overlay.ShowDetail -> ShowDetailOverlay(vm, overlay.showId)
        is Overlay.CollectionDetail -> CollectionDetailOverlay(vm, overlay.name, overlay.kind)
        Overlay.EditProfile -> EditProfileOverlay(vm)
        is Overlay.LibraryShow -> LibraryShowOverlay(vm, overlay.showId)
        Overlay.UpNext -> UpNextOverlay(vm)
        Overlay.Share -> ShareOverlay(vm)
    }
}
