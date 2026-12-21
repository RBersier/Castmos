package com.example.castmos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.LikedShowRow
import com.example.castmos.ui.components.PageHeader
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Liste des podcasts aimés, regroupés par thème ; chacun ouvre ses épisodes aimés. */
@Composable
fun LikedShowsScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    val shows = vm.library.likedShows
    // Regroupement par thème (catégorie), dans l'ordre des catégories du catalogue.
    val categoryOrder = Catalog.categories.map { it.name }
    val groups = shows.groupBy { it.category }.toSortedMap(compareBy { categoryOrder.indexOf(it).let { i -> if (i < 0) Int.MAX_VALUE else i } })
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
            PageHeader(title = "Liked shows", onBack = { vm.back() })
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 12.dp),
            ) {
                Text(shows.size.toString(), style = CastmosType.Body.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                Text(if (shows.size == 1) " show saved" else " shows saved", style = CastmosType.Body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (shows.isEmpty()) {
            item { EmptyLibraryCard("No liked shows yet", "Tap the heart on a show page to save it.") }
        }
        groups.forEach { (category, categoryShows) ->
            item(key = "header-$category") {
                GroupHeader(
                    title = category,
                    count = if (categoryShows.size == 1) "1 show" else "${categoryShows.size} shows",
                    modifier = Modifier.animateItem(),
                )
            }
            items(categoryShows, key = { it.id }) { show ->
                // « Replay » : le premier épisode aimé de ce podcast (ou son premier épisode).
                val replay = Catalog.episodesOf(show.id).let { all ->
                    all.firstOrNull { vm.library.isEpisodeLiked(it.id) } ?: all.firstOrNull()
                }
                LikedShowRow(
                    show = show,
                    replayTitle = replay?.title,
                    onClick = { vm.openOverlay(Overlay.LibraryShow(show.id)) },
                    showCategory = false,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}
