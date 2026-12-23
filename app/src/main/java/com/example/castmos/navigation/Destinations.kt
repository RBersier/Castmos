package com.example.castmos.navigation

/** Onglets de la barre de navigation inférieure. */
enum class Tab { Home, Search, Profile }

/** Écrans pleine page. Chaque écran appartient à un onglet (celui qui reste sélectionné). */
sealed class Screen(val tab: Tab) {
    data object Home : Screen(Tab.Home)
    data object Search : Screen(Tab.Search)
    data object Profile : Screen(Tab.Profile)
    data object ContinueListening : Screen(Tab.Home)
    data object Trending : Screen(Tab.Search)
    data object BrowseCategories : Screen(Tab.Search)
    data object LikedEpisodes : Screen(Tab.Profile)
    data object LikedShows : Screen(Tab.Profile)

    companion object {
        fun root(tab: Tab): Screen = when (tab) {
            Tab.Home -> Home
            Tab.Search -> Search
            Tab.Profile -> Profile
        }
    }
}

/** Filtres de la recherche (« Search in »). */
enum class SearchScope(val label: String, val placeholder: String, val unit: String, val unitPlural: String) {
    Shows("Shows", "Search shows…", "show", "shows"),
    Episodes("Episodes", "Search episodes…", "episode", "episodes"),
    Channels("Channels", "Search channels…", "channel", "channels"),
    Categories("Categories", "Search categories…", "category", "categories"),
}

enum class CollectionKind(val label: String) { Category("Category"), Channel("Channel") }

/**
 * Panneaux affichés par-dessus l'écran courant (les « overlays » du prototype).
 * Ils sont empilés : la flèche retour revient au panneau précédent, la croix ferme tout.
 */
sealed interface Overlay {
    data object NowPlaying : Overlay
    data class EpisodeDetails(val episodeId: Int) : Overlay
    data class PodcastDetails(val showId: String) : Overlay
    data object SearchFocus : Overlay
    data class SearchResults(val query: String, val scope: SearchScope) : Overlay
    data class ShowDetail(val showId: String) : Overlay
    data class CollectionDetail(val name: String, val kind: CollectionKind) : Overlay
    data object EditProfile : Overlay
    data class LibraryShow(val showId: String) : Overlay
    data object UpNext : Overlay
    data object Share : Overlay
}
