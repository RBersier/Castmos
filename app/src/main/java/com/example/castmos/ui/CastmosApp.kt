package com.example.castmos.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.castmos.navigation.Overlay
import com.example.castmos.navigation.Screen
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.BottomDock
import com.example.castmos.ui.overlays.OverlayHost
import com.example.castmos.ui.screens.BrowseCategoriesScreen
import com.example.castmos.ui.screens.ContinueListeningScreen
import com.example.castmos.ui.screens.HomeScreen
import com.example.castmos.ui.screens.LikedEpisodesScreen
import com.example.castmos.ui.screens.LikedShowsScreen
import com.example.castmos.ui.screens.ProfileScreen
import com.example.castmos.ui.screens.SearchScreen
import com.example.castmos.ui.screens.TrendingScreen
import com.example.castmos.ui.theme.CastmosColors

/**
 * Racine de l'application : écran courant, mini-lecteur + navigation en bas,
 * et panneaux superposés au-dessus de l'ensemble.
 */
@Composable
fun CastmosApp(vm: CastmosViewModel) {
    BackHandler(enabled = vm.canGoBack) { vm.back() }

    // Confirmation d'une action (ex. « Profile updated ») affichée au-dessus du dock.
    val snackbarHostState = remember { SnackbarHostState() }
    val message = vm.pendingMessage
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            vm.messageShown()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = CastmosColors.Canvas,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CastmosColors.RaisedSurface,
                        contentColor = CastmosColors.TextPrimary,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.border(1.dp, CastmosColors.RaisedBorder, RoundedCornerShape(16.dp)),
                    )
                }
            },
            bottomBar = {
                BottomDock(
                    player = vm.player,
                    currentTab = vm.currentTab,
                    onTabSelected = vm::selectTab,
                    onOpenNowPlaying = { vm.openOverlay(Overlay.NowPlaying) },
                )
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = vm.currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen",
            ) { screen ->
                ScreenContent(vm, screen, innerPadding)
            }
        }
        OverlayHost(vm)
    }
}

@Composable
private fun ScreenContent(vm: CastmosViewModel, screen: Screen, padding: PaddingValues) {
    when (screen) {
        Screen.Home -> HomeScreen(vm, padding)
        Screen.Search -> SearchScreen(vm, padding)
        Screen.Profile -> ProfileScreen(vm, padding)
        Screen.ContinueListening -> ContinueListeningScreen(vm, padding)
        Screen.Trending -> TrendingScreen(vm, padding)
        Screen.BrowseCategories -> BrowseCategoriesScreen(vm, padding)
        Screen.LikedEpisodes -> LikedEpisodesScreen(vm, padding)
        Screen.LikedShows -> LikedShowsScreen(vm, padding)
    }
}
