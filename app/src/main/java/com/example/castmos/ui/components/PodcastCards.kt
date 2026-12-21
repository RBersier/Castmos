package com.example.castmos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Category
import com.example.castmos.data.Show
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Carte de recommandation du fil d'accueil (« Feed »). */
@Composable
fun FeedCard(show: Show, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .heightIn(min = 108.dp)
            .cardSurface(Color(0xFF1B172A), Color(0xFF362E48), shape)
            .clickable(role = Role.Button, onClickLabel = "Open ${show.title} details", onClick = onClick),
    ) {
        Canvas(Modifier.matchParentSize()) {
            // Traînée orbitale décorative en haut à droite.
            drawArc(
                color = Color(0xFF534770),
                startAngle = 200f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(size.width * 0.5f, size.height * 0.2f),
                size = Size(size.width * 0.45f, size.height * 0.45f),
                style = Stroke(1.dp.toPx()),
            )
        }
        Icon(
            CastmosIcons.ArrowUpRight,
            contentDescription = null,
            tint = CastmosColors.TextSecondary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 16.dp)
                .size(12.dp),
        )
        Column(Modifier.padding(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 8.dp)) {
            ShowCover(show, size = 52.dp, cornerRadius = 8.dp)
            Spacer(Modifier.height(3.dp))
            Text(
                show.title,
                style = CastmosType.Body.copy(fontWeight = FontWeight.Bold),
                color = CastmosColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(show.category, style = CastmosType.Label, color = CastmosColors.TextSecondary)
        }
    }
}

/** Tuile de podcast tendance (grille 3 colonnes). */
@Composable
fun TrendingTile(
    show: Show,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverSize: Dp = 68.dp,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .cardSurface(CastmosColors.Surface, CastmosColors.SurfaceBorder, shape)
            .clickable(role = Role.Button, onClickLabel = "Open ${show.title}", onClick = onClick)
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 6.dp),
    ) {
        ShowCover(show, size = coverSize, cornerRadius = 12.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(6.dp))
        Text(
            show.title,
            style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = CastmosColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(show.category, style = CastmosType.Label, color = CastmosColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Tuile de catégorie colorée avec halo orbital et pictogramme. */
@Composable
fun CategoryTile(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .heightIn(min = height)
            .cardSurface(category.background, category.border, shape)
            .clickable(role = Role.Button, onClickLabel = "Open ${category.name}", onClick = onClick),
    ) {
        Canvas(Modifier.matchParentSize()) {
            val haloWidth = 68.dp.toPx()
            val left = size.width - 54.dp.toPx()
            drawOval(category.halo, topLeft = Offset(left, -6.dp.toPx()), size = Size(haloWidth, size.height + 12.dp.toPx()))
            drawOval(
                category.border,
                topLeft = Offset(left + 4.dp.toPx(), -12.dp.toPx()),
                size = Size(haloWidth, size.height + 16.dp.toPx()),
                style = Stroke(1.dp.toPx()),
            )
            drawCircle(category.accent.copy(alpha = 0.55f), radius = 1.dp.toPx(), center = Offset(size.width - 15.dp.toPx(), 15.dp.toPx()))
        }
        Icon(
            category.glyph,
            contentDescription = null,
            tint = category.accent,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .size(21.dp),
        )
        Text(
            category.name,
            style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
            color = CastmosColors.TextPrimary,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp, end = 60.dp, top = 8.dp, bottom = 8.dp),
        )
    }
}

/** Ligne de la page « Liked shows ». */
@Composable
fun LikedShowRow(
    show: Show,
    replayTitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCategory: Boolean = true,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .cardSurface(CastmosColors.Surface, Color(0xFF433354), shape)
            .clickable(role = Role.Button, onClickLabel = "Open liked episodes from ${show.title}", onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShowCover(show, size = 44.dp, cornerRadius = 8.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(show.title, style = CastmosType.Title, color = CastmosColors.TextPrimary)
            if (showCategory) Text(show.category, style = CastmosType.Label, color = CastmosColors.Lavender)
            if (replayTitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Replay · $replayTitle",
                    style = CastmosType.Label,
                    color = CastmosColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(CastmosIcons.Chevron, null, tint = CastmosColors.TextSecondary, modifier = Modifier.size(12.dp))
    }
}

/** Carte de la bibliothèque du profil (Liked episodes / Liked shows). */
@Composable
fun LibraryCard(
    count: Int,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .heightIn(min = 76.dp)
            .cardSurface(CastmosColors.Surface, CastmosColors.SurfaceBorderSoft, shape)
            .clickable(role = Role.Button, onClickLabel = "Open $label", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        // Icône et nombre sur la même ligne, libellé dessous.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(30.dp)
                    .cardSurface(Color(0xFF332249), Color(0xFF332249), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = CastmosColors.Lavender, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(count.toString(), style = CastmosType.Heading, color = CastmosColors.TextPrimary, modifier = Modifier.weight(1f))
            Icon(CastmosIcons.ChevronSmall, null, tint = CastmosColors.TextSecondary, modifier = Modifier.size(8.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.TextSecondary)
    }
}

/** Petit compteur des totaux de profil (« Lifetime totals »). */
@Composable
fun MetricTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .cardSurface(Color(0xFF151021), CastmosColors.SurfaceBorderSoft, RoundedCornerShape(12.dp))
            // Chiffre et libellé lus ensemble par TalkBack (« 14, Shows completed »).
            .semantics(mergeDescendants = true) {}
            .padding(8.dp),
    ) {
        Text(value, style = CastmosType.Heading, color = CastmosColors.TextPrimary)
        Text(
            label,
            style = CastmosType.Caption.copy(fontWeight = FontWeight.SemiBold),
            color = CastmosColors.TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Ligne de largeur pleine (utilitaire pour les grilles à cellules égales). */
@Composable
fun <T> GridRows(
    items: List<T>,
    columns: Int,
    spacing: Dp,
    modifier: Modifier = Modifier,
    cell: @Composable (T, Modifier) -> Unit,
) {
    Column(modifier, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing)) {
        items.chunked(columns).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing)) {
                rowItems.forEach { item -> cell(item, Modifier.weight(1f)) }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
