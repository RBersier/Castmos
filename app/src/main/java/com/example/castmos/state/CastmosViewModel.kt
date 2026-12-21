package com.example.castmos.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.castmos.data.Catalog
import com.example.castmos.data.ListeningPeriod
import com.example.castmos.data.ProfileIdentity
import com.example.castmos.navigation.Overlay
import com.example.castmos.navigation.Screen
import com.example.castmos.navigation.Tab
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * État global de l'application : navigation, panneaux ouverts, lecteur, bibliothèque,
 * recherche et profil. Survit aux changements de configuration (rotation…).
 */
class CastmosViewModel : ViewModel() {

    val library = LibraryState()
    val player = PlayerState(likedEpisodes = { library.likedEpisodeIds })
    val search = SearchState()

    // --- Profil -------------------------------------------------------------------------------

    var identity: ProfileIdentity by mutableStateOf(Catalog.identities.first())
        private set
    var listeningPeriod: ListeningPeriod by mutableStateOf(ListeningPeriod.Last7Days)
        private set

    fun saveIdentity(value: ProfileIdentity) {
        identity = value
        showMessage("Profile updated")
    }

    // --- Messages de confirmation (Snackbar) ----------------------------------------------------

    /** Message à afficher une fois dans la Snackbar, puis effacé par [messageShown]. */
    var pendingMessage: String? by mutableStateOf(null)
        private set

    fun showMessage(text: String) {
        pendingMessage = text
    }

    fun messageShown() {
        pendingMessage = null
    }

    fun selectPeriod(value: ListeningPeriod) {
        listeningPeriod = value
    }

    // --- Navigation ---------------------------------------------------------------------------

    private var screenStack: List<Screen> by mutableStateOf(listOf(Screen.Home))
    var overlays: List<Overlay> by mutableStateOf(emptyList())
        private set

    val currentScreen: Screen get() = screenStack.last()
    val currentTab: Tab get() = currentScreen.tab

    fun selectTab(tab: Tab) {
        overlays = emptyList()
        screenStack = if (tab == Tab.Home) listOf(Screen.Home) else listOf(Screen.Home, Screen.root(tab))
    }

    fun navigate(screen: Screen) {
        overlays = emptyList()
        screenStack = screenStack + screen
    }

    fun openOverlay(overlay: Overlay) {
        overlays = overlays + overlay
    }

    /** Remplace le panneau courant (équivalent du « swap overlay » du prototype). */
    fun replaceOverlay(overlay: Overlay) {
        overlays = overlays.dropLast(1) + overlay
    }

    fun popOverlay() {
        overlays = overlays.dropLast(1)
    }

    fun closeOverlays() {
        overlays = emptyList()
    }

    /** Retour système : ferme d'abord un panneau, puis revient à l'écran précédent. */
    fun back(): Boolean = when {
        overlays.isNotEmpty() -> {
            popOverlay(); true
        }
        screenStack.size > 1 -> {
            screenStack = screenStack.dropLast(1); true
        }
        else -> false
    }

    val canGoBack: Boolean get() = overlays.isNotEmpty() || screenStack.size > 1

    // --- Lecture simulée ----------------------------------------------------------------------

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                player.tick()
            }
        }
    }
}
