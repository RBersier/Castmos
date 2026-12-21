package com.example.castmos.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.CollectionKind
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.CategoryTile
import com.example.castmos.ui.components.GridRows
import com.example.castmos.ui.components.PageHeader
import com.example.castmos.ui.components.TrendingTile
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Liste complète « Trending » (ouverte par « See more »). */
@Composable
fun TrendingScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    FullListScaffold(
        title = "Trending",
        count = "${Catalog.trending.size} podcasts",
        onBack = { vm.back() },
        contentPadding = contentPadding,
    ) {
        GridRows(items = Catalog.trending, columns = 3, spacing = 8.dp) { show, modifier ->
            TrendingTile(
                show,
                onClick = { vm.openOverlay(Overlay.ShowDetail(show.id)) },
                modifier = modifier,
                coverSize = 80.dp,
            )
        }
    }
}

/** Liste complète « Browse categories » (ouverte par « See more »). */
@Composable
fun BrowseCategoriesScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    FullListScaffold(
        title = "Browse categories",
        count = "${Catalog.categories.size} categories",
        onBack = { vm.back() },
        contentPadding = contentPadding,
    ) {
        GridRows(items = Catalog.categories, columns = 2, spacing = 8.dp) { category, modifier ->
            CategoryTile(
                category,
                onClick = { vm.openOverlay(Overlay.CollectionDetail(category.name, CollectionKind.Category)) },
                modifier = modifier,
                height = 120.dp,
            )
        }
    }
}

/** Gabarit commun des listes complètes : en-tête avec retour, compteur, contenu défilant. */
@Composable
internal fun FullListScaffold(
    title: String,
    count: String,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 24.dp),
    ) {
        PageHeader(title = title, onBack = onBack, modifier = Modifier.padding(top = 1.dp))
        Spacer(Modifier.height(12.dp))
        Text(count, style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}
