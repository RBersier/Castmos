package com.example.castmos

import com.example.castmos.data.Catalog
import com.example.castmos.navigation.SearchScope
import com.example.castmos.state.LibraryState
import com.example.castmos.state.PlayerState
import com.example.castmos.state.QueueScope
import com.example.castmos.state.RepeatMode
import com.example.castmos.state.SearchResult
import com.example.castmos.state.SearchState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerStateTest {

    private val library = LibraryState()
    private val player = PlayerState { library.likedEpisodeIds }

    @Test
    fun startsOnTheQuietSideOfTheMoonWith18MinutesLeft() {
        assertEquals(0, player.currentEpisodeId)
        assertTrue(player.isPlaying)
        assertEquals(18, player.remainingMinutes(0))
    }

    @Test
    fun nextFollowsTheShowEpisodesThenStopsAtTheEnd() {
        player.play(0) // Orbital Notes : épisodes 0 et 27
        player.skipToNext()
        assertEquals(27, player.currentEpisodeId)
        player.skipToNext()
        assertEquals(27, player.currentEpisodeId)
        assertFalse(player.isPlaying)
        assertTrue(player.queueComplete)
    }

    @Test
    fun repeatAllWrapsAroundTheQueue() {
        player.play(27)
        player.cycleRepeat()
        assertEquals(RepeatMode.All, player.repeat)
        player.skipToNext()
        assertEquals(0, player.currentEpisodeId)
    }

    @Test
    fun repeatOneRestartsTheEpisodeAtTheEnd() {
        player.play(17)
        player.cycleRepeat(); player.cycleRepeat()
        assertEquals(RepeatMode.One, player.repeat)
        player.seekTo(1f)
        player.tick()
        assertEquals(17, player.currentEpisodeId)
        assertEquals(0, player.positionSeconds)
    }

    @Test
    fun likedQueueUsesShuffleOrderWhenShuffleIsOn() {
        player.play(1, QueueScope.Liked)
        player.toggleShuffle()
        player.skipToNext()
        // Ordre aléatoire fixe du prototype : The Lighthouse Logbook → The Shape of Empty Space.
        assertEquals(5, player.currentEpisodeId)
    }

    @Test
    fun upNextListsTheFollowingLikedEpisodes() {
        player.play(1, QueueScope.Liked)
        assertEquals(listOf(2, 3, 4, 5, 6), player.upNext().map { it.id })
    }

    @Test
    fun searchFindsShowsAndChannelsForSpace() {
        val search = SearchState()
        val shows = search.results("space", SearchScope.Shows).map { (it as SearchResult.ShowResult).show.title }
        assertTrue("Orbital Notes" in shows)
        assertTrue("Deep Signal" in shows)
        val channels = search.results("space", SearchScope.Channels).map { it.title }
        assertEquals(listOf("Far Reach Audio"), channels)
    }

    @Test
    fun catalogMatchesThePrototypeLibraryCounts() {
        assertEquals(44, Catalog.episodes.size)
        assertEquals(24, library.likedEpisodeIds.size)
        assertEquals(8, library.likedShowIds.size)
        assertEquals(Catalog.episodes.size, Catalog.shuffleOrder.toSet().size)
    }
}
