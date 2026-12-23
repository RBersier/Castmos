package com.example.castmos.ui.overlays

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.CollectionKind
import com.example.castmos.navigation.Overlay
import com.example.castmos.navigation.SearchScope
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.state.SearchResult
import com.example.castmos.ui.components.Divider
import com.example.castmos.ui.components.FilterChip
import com.example.castmos.ui.components.GlyphTile
import com.example.castmos.ui.components.OverlayHeader
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.PanelRow
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Saisie de la recherche : champ actif, filtre « Search in » et recherches récentes. */
@Composable
fun SearchFocusOverlay(vm: CastmosViewModel) {
    val search = vm.search
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    fun submit(text: String, scope: SearchScope? = search.scope) {
        if (text.isBlank()) return
        search.remember(text)
        vm.openOverlay(Overlay.SearchResults(text.trim(), scope ?: search.bestScopeFor(text)))
    }

    // Hauteur fixe (tout l'espace au-dessus du clavier) : le panneau et le champ ne bougent
    // pas pendant la saisie ; seule la zone sous les filtres défile.
    val listScroll = rememberScrollState()
    LaunchedEffect(query) { listScroll.scrollTo(0) }

    OverlayPanel(title = "Search", border = MaterialTheme.colorScheme.outline, modifier = Modifier.fillMaxHeight(), scrollable = false) {
        OverlayHeader("Search", onBack = vm::popOverlay)

        // Champ de saisie : `OutlinedTextField` Material 3.
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(search.placeholder, style = CastmosType.Title.copy(fontWeight = FontWeight.Normal)) },
            leadingIcon = { Icon(CastmosIcons.Magnifier, null, modifier = Modifier.size(18.dp)) },
            trailingIcon = if (query.isNotEmpty()) {
                { TextButton(onClick = { submit(query) }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)) { Text("Go", style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold)) } }
            } else null,
            singleLine = true,
            textStyle = CastmosType.Title,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit(query) }),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                unfocusedBorderColor = CastmosColors.FieldBorder,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedLeadingIconColor = MaterialTheme.colorScheme.tertiary,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.tertiary,
                focusedTrailingIconColor = MaterialTheme.colorScheme.tertiary,
                unfocusedTrailingIconColor = MaterialTheme.colorScheme.tertiary,
                cursorColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp)
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )

        Text(
            "Search in",
            style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 10.dp),
        )
        ScopeChips(
            selected = search.scope,
            onSelected = search::toggleScope,
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(listScroll),
        ) {
            if (query.isBlank()) {
                Row(
                    Modifier
                        .padding(start = 16.dp, end = 8.dp, top = 6.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Recent searches", style = CastmosType.Subtitle, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    if (search.recentSearches.isNotEmpty()) {
                        TextAction("Clear", onClick = search::clearRecent, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
                if (search.recentSearches.isEmpty()) {
                    Text(
                        "No recent searches",
                        style = CastmosType.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp),
                    )
                }
                Column(Modifier.padding(horizontal = 16.dp)) {
                    search.recentSearches.forEach { recent ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .clickable(role = Role.Button, onClickLabel = "Search $recent again") { submit(recent, search.scope) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(CastmosIcons.Clock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 3.dp).size(18.dp))
                                Text(
                                    recent,
                                    style = CastmosType.Title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 12.dp).weight(1f),
                                )
                                Icon(CastmosIcons.ArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp).size(14.dp))
                            }
                            TextAction("Remove", onClick = { search.removeRecent(recent) }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Divider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                // Recherche en temps réel : les résultats suivent la saisie, sans valider.
                val liveScope = search.scope ?: search.bestScopeFor(query)
                SearchResultsList(
                    vm = vm,
                    query = query.trim(),
                    scope = liveScope,
                    onResultOpened = { search.remember(query) },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

/** Résultats d'une recherche, filtrables par type. */
@Composable
fun SearchResultsOverlay(vm: CastmosViewModel, query: String, scope: SearchScope) {
    OverlayPanel(title = "Search results", border = CastmosColors.BorderMuted) {
        OverlayHeader("Search results", onBack = vm::popOverlay)

        Row(
            Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp)
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .cardSurface(MaterialTheme.colorScheme.surface, CastmosColors.BorderMuted, RoundedCornerShape(16.dp))
                .padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(CastmosIcons.Magnifier, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
            Text(
                query,
                style = CastmosType.Title,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 12.dp).weight(1f),
            )
            TextAction("Clear", onClick = vm::popOverlay, color = MaterialTheme.colorScheme.tertiary)
        }

        ScopeChips(
            selected = scope,
            onSelected = { vm.replaceOverlay(Overlay.SearchResults(query, it)) },
        )

        SearchResultsList(vm = vm, query = query, scope = scope)
    }
}

/**
 * Liste des résultats d'une recherche (compteur, état vide, lignes).
 * Partagée par la saisie en temps réel et par le panneau « Search results ».
 */
@Composable
private fun SearchResultsList(
    vm: CastmosViewModel,
    query: String,
    scope: SearchScope,
    modifier: Modifier = Modifier,
    onResultOpened: () -> Unit = {},
) {
    val player = vm.player
    val results = vm.search.results(query, scope)
    Column(modifier) {
        Text(
            "${results.size} ${if (results.size == 1) scope.unit else scope.unitPlural}",
            style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, bottom = 6.dp),
        )
        if (results.isEmpty()) {
            Text(
                "No ${scope.unitPlural} match “$query”. Try another filter or keyword.",
                style = CastmosType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            results.forEach { result ->
                when (result) {
                    is SearchResult.ShowResult -> PanelRow(
                        title = result.title,
                        meta = result.meta,
                        onClick = { onResultOpened(); vm.openOverlay(Overlay.ShowDetail(result.show.id)) },
                        leading = { ShowCover(result.show, size = 40.dp, cornerRadius = 8.dp) },
                    )
                    is SearchResult.EpisodeResult -> PanelRow(
                        title = result.title,
                        meta = result.meta,
                        onClick = {
                            onResultOpened()
                            player.play(result.episode.id)
                            vm.closeOverlays()
                            vm.openOverlay(Overlay.NowPlaying)
                        },
                        onClickLabel = "Play",
                        leading = { ShowCover(Catalog.show(result.episode.showId), size = 40.dp, cornerRadius = 8.dp) },
                        trailingIcon = CastmosIcons.PlaySmall,
                        trailingTint = MaterialTheme.colorScheme.primary,
                    )
                    is SearchResult.ChannelResult -> PanelRow(
                        title = result.title,
                        meta = result.meta,
                        onClick = { onResultOpened(); vm.openOverlay(Overlay.CollectionDetail(result.channel.name, CollectionKind.Channel)) },
                        leading = { GlyphTile(CastmosIcons.ChannelTile) },
                    )
                    is SearchResult.CategoryResult -> PanelRow(
                        title = result.title,
                        meta = result.meta,
                        onClick = { onResultOpened(); vm.openOverlay(Overlay.CollectionDetail(result.category.name, CollectionKind.Category)) },
                        leading = { GlyphTile(result.category.glyph, tint = result.category.accent) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScopeChips(selected: SearchScope?, onSelected: (SearchScope) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SearchScope.entries.forEach { scope ->
            FilterChip(label = scope.label, selected = scope == selected, onClick = { onSelected(scope) })
        }
    }
}

@Composable
private fun TextAction(text: String, onClick: () -> Unit, color: Color) {
    TextButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Text(text, style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold))
    }
}
