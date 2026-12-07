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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.castmos.navigation.Overlay
import com.example.castmos.navigation.Screen
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.AstronautAvatar
import com.example.castmos.ui.components.LibraryCard
import com.example.castmos.ui.components.ListeningActivityCard
import com.example.castmos.ui.components.MetricTile
import com.example.castmos.ui.components.OutlineButton
import com.example.castmos.ui.components.SectionHeader
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Profil : identité, bibliothèque, statistiques d'écoute et totaux. */
@Composable
fun ProfileScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 24.dp),
    ) {
        Text(
            "Profile",
            style = CastmosType.Display,
            color = CastmosColors.TextPrimary,
            modifier = Modifier
                .padding(top = 16.dp)
                .semantics { heading() },
        )
        Spacer(Modifier.height(20.dp))
        IdentityCard(vm)

        Spacer(Modifier.height(30.dp))
        SectionHeader("Library")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LibraryCard(
                count = vm.library.likedEpisodeIds.size,
                label = "Liked episodes",
                icon = CastmosIcons.Episodes,
                onClick = { vm.navigate(Screen.LikedEpisodes) },
                modifier = Modifier.weight(1f),
            )
            LibraryCard(
                count = vm.library.likedShowIds.size,
                label = "Liked shows",
                icon = CastmosIcons.Shows,
                onClick = { vm.navigate(Screen.LikedShows) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(28.dp))
        SectionHeader("Listening stats")
        Spacer(Modifier.height(12.dp))
        ListeningActivityCard(period = vm.listeningPeriod, onPeriodSelected = vm::selectPeriod)

        Spacer(Modifier.height(16.dp))
        Text("Lifetime totals", style = CastmosType.Title, color = CastmosColors.TextPrimary, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile("14", "Shows completed", Modifier.weight(1f))
            MetricTile("8", "Active shows", Modifier.weight(1f))
            MetricTile("386", "Episodes played", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun IdentityCard(vm: CastmosViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(CastmosColors.Surface, CastmosColors.SurfaceBorderSoft, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AstronautAvatar()
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                vm.identity.name,
                style = CastmosType.Heading,
                color = CastmosColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    vm.identity.handle,
                    style = CastmosType.BodySmall,
                    color = CastmosColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                OutlineButton(
                    text = "Edit profile",
                    onClick = { vm.openOverlay(Overlay.EditProfile) },
                    background = Color.Transparent,
                    border = Color(0xFF634E81),
                    textColor = CastmosColors.Lavender,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}
