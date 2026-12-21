package com.example.castmos.ui.overlays

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Slider
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.state.PlayerState
import com.example.castmos.state.QueueScope
import com.example.castmos.state.RepeatMode
import com.example.castmos.ui.components.CloseButton
import com.example.castmos.ui.components.Divider
import com.example.castmos.ui.components.LikeButton
import com.example.castmos.ui.components.OutlineButton
import com.example.castmos.ui.components.OverlayHeader
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.ProgressLine
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.components.TransportButton
import com.example.castmos.ui.components.panelPadding
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Lecteur complet : progression, commandes, aimer, partager, file d'attente. */
@Composable
fun NowPlayingOverlay(vm: CastmosViewModel) {
    val player = vm.player
    val episode = player.currentEpisode
    val show = player.currentShow

    OverlayPanel(title = "Now playing") {
        OverlayHeader("Now playing", trailing = { CloseButton(onClick = vm::closeOverlays) })

        // Pochette + titre (ouvre les détails de l'épisode) et bouton « aimer ».
        Row(
            Modifier
                .panelPadding()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClickLabel = "Open episode details") {
                        vm.replaceOverlay(Overlay.EpisodeDetails(episode.id))
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShowCover(show, size = 76.dp, cornerRadius = 16.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        episode.title,
                        style = CastmosType.Subtitle.copy(lineHeight = CastmosType.Subtitle.fontSize * 1.3f),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        show.title,
                        style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.tertiary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            LikeButton(
                liked = vm.library.isEpisodeLiked(episode.id),
                onClick = { vm.library.toggleEpisode(episode.id) },
                contentDescription = "Like episode",
            )
        }

        // Progression et temps.
        Text(
            text = queueLabel(vm),
            style = CastmosType.Caption.copy(fontWeight = if (player.scope == QueueScope.Liked) FontWeight.SemiBold else FontWeight.Normal),
            color = if (player.scope == QueueScope.Liked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .panelPadding()
                .padding(top = 19.dp),
        )
        SeekBar(player, Modifier.panelPadding().padding(top = 6.dp))
        Row(Modifier.panelPadding().fillMaxWidth()) {
            Text(formatTime(player.positionSeconds), style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(formatTime(episode.durationSeconds), style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Commandes de lecture.
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp),
            // Aligné en haut : les boutons de 48 dp sont décalés pour être centrés sur le bouton de 64 dp.
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TransportWithCaption(
                caption = "Shuffle",
                active = player.shuffle,
            ) {
                TransportButton(CastmosIcons.Shuffle, "Shuffle", player::toggleShuffle, active = player.shuffle)
            }
            TransportButton(CastmosIcons.TransportPrevious, "Previous episode", player::skipToPrevious, Modifier.padding(top = 8.dp), iconSize = 14.dp)
            PlayPauseButton(player)
            TransportButton(CastmosIcons.TransportNext, "Next episode", player::skipToNext, Modifier.padding(top = 8.dp), iconSize = 14.dp)
            TransportWithCaption(
                caption = player.repeat.caption,
                active = player.repeat != RepeatMode.Off,
            ) {
                Box {
                    TransportButton(
                        CastmosIcons.Repeat,
                        "Repeat: ${player.repeat.caption}",
                        player::cycleRepeat,
                        active = player.repeat != RepeatMode.Off,
                    )
                    if (player.repeat == RepeatMode.One) RepeatOneBadge(Modifier.align(Alignment.TopEnd))
                }
            }
        }

        Divider(Modifier.panelPadding().padding(top = 16.dp), color = CastmosColors.RaisedBorder)

        // Actions secondaires.
        OutlineButton(
            text = "All episodes",
            icon = CastmosIcons.EpisodeList,
            onClick = { vm.openOverlay(Overlay.ShowDetail(show.id)) },
            modifier = Modifier
                .panelPadding()
                .padding(top = 21.dp)
                .fillMaxWidth(),
            trailing = {
                Text(show.title, style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.tertiary, maxLines = 1)
                Icon(CastmosIcons.Chevron, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(10.dp))
            },
        )
        Row(
            Modifier
                .panelPadding()
                .padding(top = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlineButton(text = "Share", icon = CastmosIcons.Share, onClick = { vm.openOverlay(Overlay.Share) })
            OutlineButton(text = "Up next", icon = CastmosIcons.UpNext, onClick = { vm.openOverlay(Overlay.UpNext) })
        }
    }
}

private fun queueLabel(vm: CastmosViewModel): String {
    val player = vm.player
    if (player.scope != QueueScope.Liked) return "Listening progress"
    return if (player.queueComplete) "Liked episodes · Queue complete"
    else "Liked episodes · ${vm.library.likedEpisodeIds.size} saved"
}

/**
 * Barre de progression interactive : `Slider` Material 3 (toucher ou glisser pour se déplacer
 * dans l'épisode), dessiné comme une fine ligne de progression, sans poignée.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeekBar(player: PlayerState, modifier: Modifier = Modifier) {
    Slider(
        value = player.progressFraction,
        onValueChange = player::seekTo,
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics { contentDescription = "Listening progress" },
        thumb = { Spacer(Modifier.size(0.dp)) },
        track = {
            ProgressLine(player.progressFraction, Modifier.fillMaxWidth(), height = 4.dp, track = CastmosColors.SeekTrack)
        },
    )
}

/** Gros bouton lecture/pause : `FilledIconButton` Material 3. */
@Composable
private fun PlayPauseButton(player: PlayerState) {
    FilledIconButton(
        onClick = player::togglePlayPause,
        modifier = Modifier.size(64.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.background,
        ),
    ) {
        Icon(
            if (player.isPlaying) CastmosIcons.LargePause else CastmosIcons.LargePlay,
            contentDescription = if (player.isPlaying) "Pause" else "Play",
            modifier = Modifier
                .size(24.dp)
                .offset(x = if (player.isPlaying) 0.dp else 2.dp),
        )
    }
}

@Composable
private fun TransportWithCaption(caption: String, active: Boolean, button: @Composable () -> Unit) {
    Column(Modifier.padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        button()
        Text(
            caption,
            style = CastmosType.Caption.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal),
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RepeatOneBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(17.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .border(1.dp, CastmosColors.OverlaySurface, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("1", style = CastmosType.Caption.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimary)
    }
}

/** 1663 s → « 27:43 ». */
fun formatTime(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
