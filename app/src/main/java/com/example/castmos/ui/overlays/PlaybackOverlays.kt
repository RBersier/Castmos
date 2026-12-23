package com.example.castmos.ui.overlays

import androidx.compose.ui.semantics.role
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.Divider
import com.example.castmos.ui.components.GenericCover
import com.example.castmos.ui.components.OutlineButton
import com.example.castmos.ui.components.OverlayHeader
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.PanelRow
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

private val PlaybackBorder = CastmosColors.OverlayBorder

/** File d'attente : épisode en cours puis les cinq suivants (selon shuffle / repeat). */
@Composable
fun UpNextOverlay(vm: CastmosViewModel) {
    val player = vm.player
    val upNext = player.upNext()

    OverlayPanel(title = "Up next", border = PlaybackBorder) {
        OverlayHeader("Up next", onBack = vm::popOverlay)

        Row(
            Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(player.queueTitle, style = CastmosType.Title.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Text(
                when (upNext.size) {
                    0 -> "No episodes queued"
                    1 -> "1 episode queued"
                    else -> "${upNext.size} episodes queued"
                },
                style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Divider(Modifier.padding(horizontal = 24.dp).padding(top = 8.dp), color = PlaybackBorder)

        Text(
            "Now playing",
            style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp),
        )
        PanelRow(
            title = player.currentEpisode.title,
            meta = player.currentShow.title,
            onClick = vm::popOverlay,
            onClickLabel = "Back to Now playing",
            leading = { ShowCover(player.currentShow, size = 40.dp, cornerRadius = 8.dp) },
            trailingIcon = CastmosIcons.AudioBars,
            highlighted = true,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Column(
            Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (upNext.isEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .cardSurface(MaterialTheme.colorScheme.surface, PlaybackBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(CastmosIcons.EmptyTray, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(14.dp))
                    Text("No episodes queued", style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                }
            }
            upNext.forEachIndexed { index, episode ->
                PanelRow(
                    title = episode.title,
                    meta = Catalog.show(episode.showId).title,
                    onClick = { player.jumpTo(episode.id) },
                    onClickLabel = "Play",
                    leading = {
                        Text(
                            "%02d".format(index + 1),
                            style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.width(24.dp),
                        )
                    },
                    trailingIcon = CastmosIcons.PlaySmall,
                    trailingTint = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

private enum class ShareDestination(val label: String, val icon: ImageVector, val title: String, val body: String) {
    Messages("Messages", CastmosIcons.Messages, "Message preview ready", "This prototype did not send a message."),
    Social("Social", CastmosIcons.Social, "Social preview ready", "This prototype did not publish a post."),
}

/** Partage simulé de l'épisode en cours : choix d'une destination et aperçu. */
@Composable
fun ShareOverlay(vm: CastmosViewModel) {
    val player = vm.player
    var destination by rememberSaveable { mutableStateOf<ShareDestination?>(null) }
    val border = CastmosColors.OverlayBorder

    OverlayPanel(title = "Share episode", border = border) {
        OverlayHeader("Share episode", onBack = vm::popOverlay)

        Row(
            Modifier
                .padding(start = 24.dp, end = 24.dp, top = 16.dp)
                .fillMaxWidth()
                .cardSurface(MaterialTheme.colorScheme.surface, border, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GenericCover(size = 60.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(player.currentEpisode.title, style = CastmosType.Title, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(player.currentShow.title, style = CastmosType.BodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text(
            "Choose a destination",
            style = CastmosType.Subtitle.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 8.dp),
        )
        Row(
            Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShareDestination.entries.forEach { option ->
                val selected = destination == option
                // `Surface` Material 3 sélectionnable (bouton radio dans le groupe des destinations).
                Surface(
                    selected = selected,
                    onClick = { destination = option },
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .semantics { role = Role.RadioButton },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) CastmosColors.ShareSelectedSurface else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else border),
                ) {
                Row(
                    Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(option.icon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(19.dp))
                    Text(
                        option.label,
                        style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .weight(1f),
                    )
                    if (selected) {
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(CastmosIcons.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(10.dp))
                        }
                    }
                }
                }
            }
        }

        Row(
            Modifier
                .padding(start = 24.dp, end = 24.dp, top = 16.dp)
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .cardSurface(CastmosColors.Dock, border, RoundedCornerShape(16.dp))
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .padding(vertical = 16.dp)
                    .width(3.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CastmosColors.ChartBar),
            )
            Column(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
                Text(destination?.title ?: "Sharing preview", style = CastmosType.Title, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(
                    destination?.body ?: "Choose a destination to see a preview. Sharing stays inside this prototype.",
                    style = CastmosType.BodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        OutlineButton(
            text = "Done",
            onClick = vm::popOverlay,
            background = MaterialTheme.colorScheme.surface,
            border = CastmosColors.AccentBorder,
            textColor = CastmosColors.LavenderSoft,
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp, top = 16.dp)
                .fillMaxWidth(),
        )
    }
}
