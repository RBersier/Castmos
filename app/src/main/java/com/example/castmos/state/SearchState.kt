package com.example.castmos.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.castmos.data.Catalog
import com.example.castmos.data.Category
import com.example.castmos.data.Channel
import com.example.castmos.data.Episode
import com.example.castmos.data.Show
import com.example.castmos.navigation.SearchScope

/** Un résultat de recherche affichable sous forme de ligne (titre + métadonnées). */
sealed interface SearchResult {
    val title: String
    val meta: String

    data class ShowResult(val show: Show) : SearchResult {
        override val title get() = show.title
        override val meta get() = "${show.category} · ${show.channel}"
    }

    data class EpisodeResult(val episode: Episode) : SearchResult {
        override val title get() = episode.title
        override val meta get() = "${Catalog.show(episode.showId).title} · ${episode.durationMinutes} min"
    }

    data class ChannelResult(val channel: Channel) : SearchResult {
        override val title get() = channel.name
        override val meta get() = "Channel · ${featured(Catalog.showsOfChannel(channel.name).size)}"
    }

    data class CategoryResult(val category: Category) : SearchResult {
        override val title get() = category.name
        override val meta get() = "Category · ${featured(Catalog.showsInCategory(category.name).size)}"
    }

    private companion object {
        fun featured(count: Int) = if (count == 1) "1 featured show" else "$count featured shows"
    }
}

/** État de la recherche : filtre choisi, historique et moteur de recherche dans le catalogue. */
class SearchState {

    /** Filtre « Search in » (null = tous les types, résultats ouverts sur « Shows »). */
    var scope: SearchScope? by mutableStateOf(null)
        private set

    var recentSearches: List<String> by mutableStateOf(Catalog.initialRecentSearches)
        private set

    val placeholder: String get() = scope?.placeholder ?: "Search for a podcast…"

    fun toggleScope(value: SearchScope) {
        scope = if (scope == value) null else value
    }

    fun remember(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        recentSearches = listOf(clean) + recentSearches.filterNot { it.equals(clean, ignoreCase = true) }.take(4)
    }

    fun removeRecent(query: String) {
        recentSearches = recentSearches - query
    }

    fun clearRecent() {
        recentSearches = emptyList()
    }

    /** Type de résultats à afficher en premier pour une recherche récente. */
    fun bestScopeFor(query: String): SearchScope = SearchScope.entries.firstOrNull { results(query, it).isNotEmpty() }
        ?: SearchScope.Shows

    fun results(query: String, scope: SearchScope): List<SearchResult> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        fun String.hit() = contains(q, ignoreCase = true)
        return when (scope) {
            SearchScope.Shows -> Catalog.shows
                .filter { s -> s.title.hit() || s.category.hit() || s.channel.hit() || s.summary.hit() || s.keywords.any { it.hit() } }
                .map(SearchResult::ShowResult)
            SearchScope.Episodes -> Catalog.episodes
                .filter { e -> e.title.hit() || Catalog.show(e.showId).title.hit() || e.summary?.hit() == true }
                .map(SearchResult::EpisodeResult)
            SearchScope.Channels -> Catalog.channels
                .filter { c -> c.name.hit() || c.summary.hit() }
                .map(SearchResult::ChannelResult)
            SearchScope.Categories -> Catalog.categories
                .filter { c -> c.name.hit() || c.summary.hit() }
                .map(SearchResult::CategoryResult)
        }
    }
}
