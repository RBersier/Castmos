package com.example.castmos.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.castmos.data.ListeningPeriod
import com.example.castmos.data.ListeningStats
import com.example.castmos.data.ListeningStatsData
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/** Carte « Listening stats » : sélecteur de période, temps d'écoute total et histogramme. */
@Composable
fun ListeningActivityCard(
    period: ListeningPeriod,
    onPeriodSelected: (ListeningPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = ListeningStatsData.forPeriod(period)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardSurface(CastmosColors.Surface, CastmosColors.SurfaceBorderSoft, RoundedCornerShape(20.dp))
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        PeriodSelector(period, onPeriodSelected)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("Listening time", style = CastmosType.Label.copy(fontWeight = FontWeight.Medium), color = CastmosColors.TextSecondary)
                Text(stats.total, style = CastmosType.TitleLarge, color = CastmosColors.Primary)
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 6.dp)) {
                Text(stats.periodName, style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.TextPrimary)
                Spacer(Modifier.height(3.dp))
                Text(stats.dates, style = CastmosType.Caption, color = CastmosColors.TextSecondary)
            }
        }
        Spacer(Modifier.height(8.dp))
        BarChart(stats)
    }
}

@Composable
private fun PeriodSelector(selected: ListeningPeriod, onSelected: (ListeningPeriod) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(CastmosColors.Canvas)
            .selectableGroup(),
    ) {
        ListeningPeriod.entries.forEach { period ->
            val isSelected = period == selected
            val background by animateColorAsState(if (isSelected) CastmosColors.Primary else Color.Transparent, label = "periodBackground")
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 48.dp)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelected(period) })
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(background),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    period.tabLabel,
                    style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isSelected) CastmosColors.OnPrimary else CastmosColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun BarChart(stats: ListeningStats) {
    val description = stats.bars.joinToString(", ") { "${it.label}: ${it.minutes} min" }
    Column(Modifier.clearAndSetSemantics { contentDescription = "Listening time chart. $description" }) {
        Row(Modifier.height(96.dp)) {
            // Graduations de l'axe vertical, alignées sur les lignes de la grille.
            Box(Modifier.width(35.dp).fillMaxSize()) {
                stats.axisTicks.forEachIndexed { index, tick ->
                    Text(
                        tick,
                        style = CastmosType.Caption,
                        color = CastmosColors.TextSecondary,
                        modifier = Modifier.padding(top = (index * 40).dp),
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxSize()) {
                val heights = stats.bars.map { bar ->
                    val target = bar.minutes.toFloat() / stats.maxMinutes
                    val animated by animateFloatAsState(target, label = "bar-${bar.label}")
                    animated
                }
                Canvas(Modifier.fillMaxSize()) {
                    val grid = listOf(8.dp.toPx(), 48.dp.toPx(), 88.dp.toPx())
                    grid.forEach { y -> drawRect(CastmosColors.ChartGrid, Offset(0f, y), Size(size.width, 1.dp.toPx())) }
                    val baseline = grid.last()
                    val chartHeight = baseline - grid.first()
                    val slot = size.width / stats.bars.size
                    val barWidth = (slot * 0.45f).coerceIn(18.dp.toPx(), 34.dp.toPx())
                    heights.forEachIndexed { index, fraction ->
                        val isLast = index == heights.lastIndex
                        val empty = stats.bars[index].minutes == 0
                        val barHeight = if (empty) 2.dp.toPx() else (fraction * chartHeight).coerceAtLeast(2.dp.toPx())
                        val color = when {
                            empty -> CastmosColors.ChartBarEmpty
                            isLast -> CastmosColors.ChartBarCurrent
                            else -> CastmosColors.ChartBar
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(slot * index + (slot - barWidth) / 2, baseline - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx()),
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 35.dp)) {
            stats.bars.forEach { bar ->
                Text(
                    bar.label,
                    style = CastmosType.Caption,
                    color = CastmosColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
