package com.example.castmos.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.castmos.data.Catalog
import com.example.castmos.data.Episode
import com.example.castmos.data.Show

/** Bibliothèque de l'utilisateur : épisodes et podcasts aimés. */
class LibraryState {

    var likedEpisodeIds: Set<Int> by mutableStateOf(Catalog.initialLikedEpisodes)
        private set
    var likedShowIds: Set<String> by mutableStateOf(Catalog.initialLikedShows)
        private set

    /** Épisodes aimés, dans l'ordre du catalogue (celui de la page « Liked episodes »). */
    val likedEpisodes: List<Episode>
        get() = Catalog.episodes.filter { it.id in likedEpisodeIds }

    val likedShows: List<Show>
        get() {
            // Ordre d'affichage de la page « Liked shows » du prototype, puis les autres podcasts aimés.
            val preferred = listOf(
                "orbital-notes", "night-archive", "signal-theory", "fieldwork", "hidden-systems",
                "the-long-nowhere", "deep-signal", "the-map-room", "futureproof",
            )
            val ordered = preferred + Catalog.shows.map { it.id }.filterNot { it in preferred }
            return ordered.filter { it in likedShowIds }.map(Catalog::show)
        }

    fun isEpisodeLiked(id: Int) = id in likedEpisodeIds
    fun isShowLiked(id: String) = id in likedShowIds

    fun toggleEpisode(id: Int) {
        likedEpisodeIds = if (id in likedEpisodeIds) likedEpisodeIds - id else likedEpisodeIds + id
    }

    fun toggleShow(id: String) {
        likedShowIds = if (id in likedShowIds) likedShowIds - id else likedShowIds + id
    }

    fun removeEpisode(id: Int) {
        likedEpisodeIds = likedEpisodeIds - id
    }
}
