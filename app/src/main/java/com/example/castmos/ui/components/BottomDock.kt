package com.example.castmos.ui.components

import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRail
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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

/**
 * Bas d'écran fixe : mini-lecteur au-dessus de la barre de navigation.
 * Avec [showNavigation] à false (paysage, navigation dans une [SideNavigation]),
 * seul le mini-lecteur reste, au-dessus de la barre système.
 */
@Composable
fun BottomDock(
    player: PlayerState,
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    showNavigation: Boolean = true,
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
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 6.dp),
        )
        if (showNavigation) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CastmosColors.NavDivider),
            )
            BottomNavigation(currentTab = currentTab, onTabSelected = onTabSelected)
        } else {
            Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)).padding(bottom = 6.dp))
        }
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
    CastmosCard(modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CastmosColors.MiniPlayer, CastmosColors.MiniPlayerBorder) {
    Box(Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 4.dp)) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = "Open Now playing", onClick = onOpen)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShowCover(show, size = 40.dp, cornerRadius = 8.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        episode.title,
                        style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        show.title,
                        style = CastmosType.Label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
}

/** Barre de navigation principale : `NavigationBar` Material 3 aux couleurs Castmos. */
@Composable
fun BottomNavigation(
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
        containerColor = CastmosColors.NavBar,
        tonalElevation = 0.dp,
    ) {
        NavItem("Home", CastmosIcons.Home, currentTab == Tab.Home) { onTabSelected(Tab.Home) }
        NavItem("Search", CastmosIcons.Search, currentTab == Tab.Search) { onTabSelected(Tab.Search) }
        NavItem("Profile", CastmosIcons.Profile, currentTab == Tab.Profile) { onTabSelected(Tab.Profile) }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp)) },
        label = {
            Text(label, style = CastmosType.Label.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold))
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = CastmosColors.NavIndicator,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

/** Navigation latérale en paysage : `NavigationRail` Material 3, mêmes onglets et couleurs. */
@Composable
fun SideNavigation(
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier) {
        NavigationRail(
            containerColor = CastmosColors.NavBar,
            modifier = Modifier.fillMaxHeight(),
        ) {
            Spacer(Modifier.weight(1f))
            RailItem("Home", CastmosIcons.Home, currentTab == Tab.Home) { onTabSelected(Tab.Home) }
            RailItem("Search", CastmosIcons.Search, currentTab == Tab.Search) { onTabSelected(Tab.Search) }
            RailItem("Profile", CastmosIcons.Profile, currentTab == Tab.Profile) { onTabSelected(Tab.Profile) }
            Spacer(Modifier.weight(1f))
        }
        Box(
            Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(CastmosColors.NavDivider),
        )
    }
}

@Composable
private fun RailItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationRailItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp)) },
        label = {
            Text(label, style = CastmosType.Label.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold))
        },
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = CastmosColors.NavIndicator,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}
