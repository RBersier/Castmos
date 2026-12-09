package com.example.castmos.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Habillage visuel d'une pochette : dégradé + pictogramme teinté. */
data class CoverArt(
    val top: Color,
    val bottom: Color,
    val glyph: ImageVector,
    val tint: Color,
)

/** Un podcast (« show »). */
data class Show(
    val id: String,
    val title: String,
    val category: String,
    val channel: String,
    val summary: String,
    val cover: CoverArt,
    /** Mots-clés supplémentaires pris en compte par la recherche. */
    val keywords: List<String> = emptyList(),
)

/** Un épisode du catalogue. [id] correspond à l'ordre du catalogue du prototype. */
data class Episode(
    val id: Int,
    val title: String,
    val showId: String,
    val durationMinutes: Int,
    val summary: String? = null,
) {
    val durationSeconds: Int get() = durationMinutes * 60
}

/** Catégorie de la recherche (« Browse categories »). */
data class Category(
    val name: String,
    val summary: String,
    val glyph: ImageVector,
    val background: Color,
    val border: Color,
    val halo: Color,
    val accent: Color,
)

/** Chaîne / studio qui produit des podcasts. */
data class Channel(
    val name: String,
    val summary: String,
)

/** Identité de démonstration proposée dans « Edit profile ». */
data class ProfileIdentity(
    val name: String,
    val handle: String,
)

/** Périodes du graphique « Listening stats ». */
enum class ListeningPeriod(val tabLabel: String) {
    AllTime("All time"),
    Last12Months("12mo"),
    Last30Days("30d"),
    Last7Days("7d"),
    Last24Hours("24h"),
}

data class ChartBar(val label: String, val minutes: Int)

data class ListeningStats(
    val periodName: String,
    val dates: String,
    val total: String,
    val axisTicks: List<String>,
    val maxMinutes: Int,
    val bars: List<ChartBar>,
)

/** Épisode à reprendre sur l'accueil, et épisode récent de « Daily Cast ». */
data class DailyCastEntry(val episodeId: Int, val published: String)
