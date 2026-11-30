package com.puremusicplayer.player

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackFallbackTest {

    @Test
    fun findsNextUntriedIndexAndWrapsAround() {
        val attempted = booleanArrayOf(true, false, true, true)

        assertEquals(1, PlaybackFallback.nextUntriedIndex(3, attempted))
    }

    @Test
    fun returnsMinusOneWhenEveryIndexWasAttempted() {
        assertEquals(
            -1,
            PlaybackFallback.nextUntriedIndex(1, booleanArrayOf(true, true, true))
        )
    }

    @Test
    fun visitsEveryIndexAtMostOnceWhenAllTracksFail() {
        val attempted = BooleanArray(3)
        val visited = mutableListOf<Int>()
        var index = 1

        while (index >= 0) {
            visited += index
            attempted[index] = true
            index = PlaybackFallback.nextUntriedIndex(index, attempted)
        }

        assertEquals(listOf(1, 2, 0), visited)
        assertEquals(-1, index)
    }

    @Test
    fun returnsMinusOneForEmptyPlaylistOrInvalidCurrentIndex() {
        assertEquals(-1, PlaybackFallback.nextUntriedIndex(0, booleanArrayOf()))
        assertEquals(-1, PlaybackFallback.nextUntriedIndex(-1, booleanArrayOf(false)))
        assertEquals(-1, PlaybackFallback.nextUntriedIndex(1, booleanArrayOf(false)))
    }
}
