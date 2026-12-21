package com.example.castmos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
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
            .cardSurface(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        PeriodSelector(period, onPeriodSelected)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            // Libellé et total lus ensemble par TalkBack.
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text("Listening time", style = CastmosType.Label.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stats.total, style = CastmosType.TitleLarge, color = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 6.dp).semantics(mergeDescendants = true) {}) {
                Text(stats.periodName, style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(3.dp))
                Text(stats.dates, style = CastmosType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        BarChart(stats)
    }
}

@Composable
private fun PeriodSelector(selected: ListeningPeriod, onSelected: (ListeningPeriod) -> Unit) {
    // `SingleChoiceSegmentedButtonRow` Material 3, sans contour ni coche : pastilles jaunes sur fond sombre.
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background),
        space = 0.dp,
    ) {
        ListeningPeriod.entries.forEach { period ->
            val isSelected = period == selected
            SegmentedButton(
                selected = isSelected,
                onClick = { onSelected(period) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .heightIn(min = 40.dp),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = Color.Transparent,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                border = BorderStroke(0.dp, Color.Transparent),
                icon = {},
            ) {
                Text(
                    period.tabLabel,
                    style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    // Lu en entier par TalkBack (« Last 7 days » plutôt que « Week »).
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = ListeningStatsData.forPeriod(period).periodName
                    },
                )
            }
        }
    }
}

/** Durée lisible : « 42 min », « 3 h », « 56 h 5 min ». */
private fun formatMinutes(minutes: Int): String {
    if (minutes < 60) return "$minutes min"
    val hours = minutes / 60
    val rest = minutes % 60
    return if (rest == 0) "$hours h" else "$hours h $rest min"
}

/** Marge au-dessus de la grille, réservée à l'étiquette de la barre sélectionnée. */
private val TooltipSpace = 24.dp

/**
 * Histogramme. Un appui sur une barre la sélectionne (violet pastel) et affiche sa valeur exacte
 * au-dessus d'elle ; un second appui la désélectionne. La sélection repart à zéro
 * quand la période change.
 */
@Composable
private fun BarChart(stats: ListeningStats) {
    val description = stats.bars.joinToString(", ") { "${it.label}: ${formatMinutes(it.minutes)}" }
    var selected by remember(stats) { mutableStateOf<Int?>(null) }
    val textMeasurer = rememberTextMeasurer()
    val tooltipStyle = CastmosType.Label.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.background)

    Column(Modifier.clearAndSetSemantics { contentDescription = "Listening time chart. $description" }) {
        Row(Modifier.height(96.dp + TooltipSpace)) {
            // Graduations de l'axe vertical, alignées sur les lignes de la grille.
            Box(Modifier.width(AxisWidth).fillMaxSize()) {
                stats.axisTicks.forEachIndexed { index, tick ->
                    Text(
                        tick,
                        style = CastmosType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.padding(top = TooltipSpace + (index * 40).dp),
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxSize()) {
                val heights = stats.bars.map { bar ->
                    val target = bar.minutes.toFloat() / stats.maxMinutes
                    val animated by animateFloatAsState(target, label = "bar-${bar.label}")
                    animated
                }
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(stats) {
                            detectTapGestures { offset ->
                                val index = (offset.x / (size.width.toFloat() / stats.bars.size)).toInt()
                                    .coerceIn(0, stats.bars.lastIndex)
                                selected = if (selected == index) null else index
                            }
                        },
                ) {
                    val top = TooltipSpace.toPx()
                    val grid = listOf(top + 8.dp.toPx(), top + 48.dp.toPx(), top + 88.dp.toPx())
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
                            index == selected -> CastmosColors.ChartBarCurrent
                            empty -> CastmosColors.ChartBarEmpty
                            // Une seule barre pastel à la fois : la dernière ne l'est que sans sélection.
                            isLast && selected == null -> CastmosColors.ChartBarCurrent
                            else -> CastmosColors.ChartBar
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(slot * index + (slot - barWidth) / 2, baseline - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx()),
                        )
                    }

                    // Étiquette de la barre sélectionnée : valeur exacte au-dessus de la barre.
                    selected?.let { index ->
                        val bar = stats.bars[index]
                        val layout = textMeasurer.measure(formatMinutes(bar.minutes), tooltipStyle)
                        val padH = 8.dp.toPx()
                        val padV = 3.dp.toPx()
                        val w = layout.size.width + padH * 2
                        val h = layout.size.height + padV * 2
                        val barTop = baseline - (heights[index] * chartHeight).coerceAtLeast(2.dp.toPx())
                        val x = (slot * index + slot / 2 - w / 2).coerceIn(0f, size.width - w)
                        val y = (barTop - h - 4.dp.toPx()).coerceAtLeast(0f)
                        drawRoundRect(CastmosColors.ChartBarCurrent, Offset(x, y), Size(w, h), CornerRadius(h / 2))
                        drawText(layout, topLeft = Offset(x + padH, y + padV))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = AxisWidth)) {
            stats.bars.forEachIndexed { index, bar ->
                Text(
                    bar.label,
                    style = CastmosType.Caption.copy(fontWeight = if (index == selected) FontWeight.Bold else FontWeight.Normal),
                    color = if (index == selected) CastmosColors.ChartBarCurrent else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(
            "Tap a bar to see its exact value.",
            style = CastmosType.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** Largeur de la colonne des graduations (« 150 h », « 60 min »). */
private val AxisWidth = 44.dp
