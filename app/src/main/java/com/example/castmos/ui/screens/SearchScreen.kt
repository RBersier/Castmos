package com.example.castmos.ui.screens

import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.navigation.CollectionKind
import com.example.castmos.navigation.Overlay
import com.example.castmos.navigation.Screen
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.CategoryTile
import com.example.castmos.ui.components.GridRows
import com.example.castmos.ui.components.SectionHeader
import com.example.castmos.ui.components.TrendingTile
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Recherche : champ de recherche, podcasts tendance et catégories. */
@Composable
fun SearchScreen(vm: CastmosViewModel, contentPadding: PaddingValues) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 24.dp),
    ) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("Search", style = CastmosType.Display, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.semantics { heading() })
            Constellation(Modifier.align(Alignment.CenterEnd))
        }
        Spacer(Modifier.height(12.dp))
        SearchFieldButton(
            placeholder = vm.search.placeholder,
            onClick = { vm.openOverlay(Overlay.SearchFocus) },
        )

        Spacer(Modifier.height(6.dp))
        SectionHeader("Trending", onSeeMore = { vm.navigate(Screen.Trending) })
        Spacer(Modifier.height(2.dp))
        GridRows(items = Catalog.trending.take(6), columns = 3, spacing = 8.dp) { show, modifier ->
            TrendingTile(show, onClick = { vm.openOverlay(Overlay.ShowDetail(show.id)) }, modifier = modifier, coverSize = 60.dp)
        }

        Spacer(Modifier.height(10.dp))
        SectionHeader("Browse categories", onSeeMore = { vm.navigate(Screen.BrowseCategories) })
        Spacer(Modifier.height(2.dp))
        GridRows(items = Catalog.categories.take(6), columns = 2, spacing = 8.dp) { category, modifier ->
            CategoryTile(
                category,
                onClick = { vm.openOverlay(Overlay.CollectionDetail(category.name, CollectionKind.Category)) },
                modifier = modifier,
                height = 64.dp,
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** Champ de recherche au repos : un appui ouvre le panneau de saisie. */
@Composable
private fun SearchFieldButton(placeholder: String, onClick: () -> Unit) {
    // `Surface` Material 3 cliquable, dessinée comme un champ de saisie.
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { onClick(label = "Search") { onClick(); true } },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CastmosColors.FieldBorder),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 50.dp)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(CastmosIcons.Magnifier, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(13.dp))
            Text(placeholder, style = CastmosType.Title.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Normal), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Petite constellation décorative à droite du titre. */
@Composable
private fun Constellation(modifier: Modifier = Modifier) {
    Canvas(modifier.size(width = 70.dp, height = 30.dp)) {
        drawArc(
            color = CastmosColors.DecorArc,
            startAngle = 190f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(0f, size.height * 0.25f),
            size = Size(size.width * 0.95f, size.height * 1.3f),
            style = Stroke(1.dp.toPx()),
        )
        val star = Offset(size.width - 16.dp.toPx(), 6.dp.toPx())
        val r = 6.dp.toPx()
        drawLine(CastmosColors.DecorStar, star.copy(y = star.y - r), star.copy(y = star.y + r), 1.1.dp.toPx())
        drawLine(CastmosColors.DecorStar, star.copy(x = star.x - r), star.copy(x = star.x + r), 1.1.dp.toPx())
        drawCircle(CastmosColors.DecorDot, 1.5.dp.toPx(), Offset(size.width - 2.dp.toPx(), size.height - 4.dp.toPx()))
    }
}
