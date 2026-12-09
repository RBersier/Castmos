package com.example.castmos.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.castmos.data.Catalog
import com.example.castmos.data.Episode
import com.example.castmos.data.Show

/** Mode de répétition, dans l'ordre du bouton « Repeat » : Off → Repeat all → Repeat episode. */
enum class RepeatMode(val caption: String) {
    Off("Repeat"),
    All("Repeat all"),
    One("Repeat episode"),
}

/** Contexte de la file de lecture : les épisodes d'un podcast, ou les épisodes aimés. */
sealed interface QueueScope {
    data class OfShow(val showId: String) : QueueScope
    data object Liked : QueueScope
}

/**
 * Lecteur simulé : épisode courant, position, file d'attente, lecture aléatoire et répétition.
 * Reprend la logique des variables « Transport » du prototype, sous une forme lisible.
 *
 * @param likedEpisodes ensemble des épisodes aimés (utilisé quand la file est « Liked episodes »).
 */
class PlayerState(private val likedEpisodes: () -> Set<Int>) {

    var currentEpisodeId by mutableIntStateOf(0)
        private set
    var isPlaying by mutableStateOf(true)
        private set
    var shuffle by mutableStateOf(false)
        private set
    var repeat by mutableStateOf(RepeatMode.Off)
        private set
    var scope: QueueScope by mutableStateOf(QueueScope.OfShow("orbital-notes"))
        private set

    /** Vrai quand la file des épisodes aimés est arrivée au bout. */
    var queueComplete by mutableStateOf(false)
        private set

    /** Position de lecture mémorisée (en secondes) pour chaque épisode commencé. */
    private val progress = mutableStateMapOf<Int, Int>().apply { putAll(Catalog.initialProgress) }

    val currentEpisode: Episode get() = Catalog.episode(currentEpisodeId)
    val currentShow: Show get() = Catalog.show(currentEpisode.showId)
    val positionSeconds: Int get() = progress[currentEpisodeId] ?: 0
    val progressFraction: Float
        get() = (positionSeconds.toFloat() / currentEpisode.durationSeconds).coerceIn(0f, 1f)

    fun positionOf(episodeId: Int): Int = progress[episodeId] ?: 0
    fun hasStarted(episodeId: Int): Boolean = positionOf(episodeId) > 0

    fun remainingMinutes(episodeId: Int): Int {
        val episode = Catalog.episode(episodeId)
        val remaining = episode.durationSeconds - positionOf(episodeId)
        return ((remaining + 59) / 60).coerceAtLeast(0)
    }

    fun fractionOf(episodeId: Int): Float =
        (positionOf(episodeId).toFloat() / Catalog.episode(episodeId).durationSeconds).coerceIn(0f, 1f)

    /** Lance un épisode. Il reprend là où il s'était arrêté, sauf s'il était terminé. */
    fun play(episodeId: Int, queueScope: QueueScope = QueueScope.OfShow(Catalog.episode(episodeId).showId)) {
        currentEpisodeId = episodeId
        scope = queueScope
        queueComplete = false
        if (positionOf(episodeId) >= Catalog.episode(episodeId).durationSeconds) progress[episodeId] = 0
        isPlaying = true
    }

    fun togglePlayPause() {
        if (!isPlaying && positionSeconds >= currentEpisode.durationSeconds) progress[currentEpisodeId] = 0
        isPlaying = !isPlaying
        if (isPlaying) queueComplete = false
    }

    fun seekTo(fraction: Float) {
        progress[currentEpisodeId] = (fraction.coerceIn(0f, 1f) * currentEpisode.durationSeconds).toInt()
    }

    /** Avance la lecture ; en fin d'épisode, applique « Repeat episode » ou passe au suivant. */
    fun tick(seconds: Int = 1) {
        if (!isPlaying) return
        val next = positionSeconds + seconds
        if (next < currentEpisode.durationSeconds) {
            progress[currentEpisodeId] = next
        } else if (repeat == RepeatMode.One) {
            progress[currentEpisodeId] = 0
        } else {
            progress[currentEpisodeId] = currentEpisode.durationSeconds
            skipToNext()
        }
    }

    fun toggleShuffle() {
        shuffle = !shuffle
    }

    fun cycleRepeat() {
        repeat = RepeatMode.entries[(repeat.ordinal + 1) % RepeatMode.entries.size]
    }

    /** Ordre de lecture de la file courante (ordre du catalogue, ou ordre aléatoire fixe). */
    private fun queueOrder(): List<Int> {
        val members: Set<Int> = when (val s = scope) {
            QueueScope.Liked -> likedEpisodes()
            is QueueScope.OfShow -> Catalog.episodesOf(s.showId).map { it.id }.toSet()
        }
        val order = if (shuffle) Catalog.shuffleOrder else Catalog.episodes.map { it.id }
        return order.filter { it in members || it == currentEpisodeId }
    }

    fun skipToNext() {
        val order = queueOrder()
        val index = order.indexOf(currentEpisodeId)
        val candidate = order.getOrNull(index + 1)
            ?: if (repeat == RepeatMode.All) order.firstOrNull { it != currentEpisodeId } ?: currentEpisodeId else null
        if (candidate == null) {
            // Fin de la file : la lecture s'arrête.
            isPlaying = false
            queueComplete = true
            return
        }
        startFromBeginning(candidate)
    }

    fun skipToPrevious() {
        val order = queueOrder()
        val index = order.indexOf(currentEpisodeId)
        val candidate = order.getOrNull(index - 1)
            ?: if (repeat == RepeatMode.All) order.lastOrNull { it != currentEpisodeId } else null
        if (candidate == null) progress[currentEpisodeId] = 0 else startFromBeginning(candidate)
    }

    private fun startFromBeginning(episodeId: Int) {
        currentEpisodeId = episodeId
        progress[episodeId] = 0
        queueComplete = false
        isPlaying = true
    }

    /** Les prochains épisodes de la file (écran « Up next »). */
    fun upNext(limit: Int = 5): List<Episode> {
        val order = queueOrder()
        val index = order.indexOf(currentEpisodeId)
        val after = order.drop(index + 1)
        val wrapped = if (repeat == RepeatMode.All) order.take(index.coerceAtLeast(0)) else emptyList()
        return (after + wrapped).filter { it != currentEpisodeId }.take(limit).map(Catalog::episode)
    }

    /** Joue un épisode de la file « Up next » sans changer de contexte. */
    fun jumpTo(episodeId: Int) = startFromBeginning(episodeId)

    val queueTitle: String
        get() = when (val s = scope) {
            QueueScope.Liked -> "Liked episodes"
            is QueueScope.OfShow -> Catalog.show(s.showId).title
        }
}
