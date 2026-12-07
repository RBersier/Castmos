package com.example.castmos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.castmos.navigation.Tab
import com.example.castmos.state.PlayerState
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Bas d'écran fixe : mini-lecteur au-dessus de la barre de navigation. */
@Composable
fun BottomDock(
    player: PlayerState,
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.25f to CastmosColors.Dock,
                    1f to CastmosColors.Dock,
                ),
            ),
    ) {
        MiniPlayer(
            player = player,
            onOpen = onOpenNowPlaying,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CastmosColors.NavDivider),
        )
        BottomNavigation(currentTab = currentTab, onTabSelected = onTabSelected)
    }
}

@Composable
fun MiniPlayer(
    player: PlayerState,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val episode = player.currentEpisode
    val show = player.currentShow
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .cardSurface(CastmosColors.MiniPlayer, CastmosColors.MiniPlayerBorder, RoundedCornerShape(16.dp)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 2.dp)) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClickLabel = "Open Now playing", onClick = onOpen)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShowCover(show, size = 40.dp, cornerRadius = 8.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        episode.title,
                        style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CastmosColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        show.title,
                        style = CastmosType.Label,
                        color = CastmosColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            RoundIconButton(
                icon = if (player.isPlaying) CastmosIcons.Pause else CastmosIcons.PlayPaused,
                contentDescription = if (player.isPlaying) "Pause" else "Play",
                onClick = player::togglePlayPause,
                background = Color.Transparent,
                border = null,
                iconSize = 14.dp,
            )
            RoundIconButton(
                icon = CastmosIcons.SkipNext,
                contentDescription = "Next episode",
                onClick = player::skipToNext,
                background = Color.Transparent,
                border = null,
                iconSize = 14.dp,
            )
        }
        ProgressLine(
            fraction = player.progressFraction,
            height = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 8.dp, end = 8.dp, bottom = 2.dp)
                .fillMaxWidth(),
        )
    }
}

@Composable
fun BottomNavigation(
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CastmosColors.NavBar)
            .navigationBarsPadding()
            .height(72.dp)
            .padding(horizontal = 8.dp)
            .selectableGroup(),
    ) {
        NavItem("Home", CastmosIcons.Home, currentTab == Tab.Home, { onTabSelected(Tab.Home) }, Modifier.weight(1f))
        NavItem("Search", CastmosIcons.Search, currentTab == Tab.Search, { onTabSelected(Tab.Search) }, Modifier.weight(1f))
        NavItem("Profile", CastmosIcons.Profile, currentTab == Tab.Profile, { onTabSelected(Tab.Profile) }, Modifier.weight(1f))
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) CastmosColors.Primary else CastmosColors.TextSecondary
    Column(
        modifier = modifier
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) CastmosColors.NavIndicator else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.height(1.dp))
        Text(
            label,
            style = CastmosType.Label.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold),
            color = color,
        )
    }
}
