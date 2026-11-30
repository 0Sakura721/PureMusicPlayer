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
    fun returnsMinusOneForEmptyPlaylistOrInvalidCurrentIndex() {
        assertEquals(-1, PlaybackFallback.nextUntriedIndex(0, booleanArrayOf()))
        assertEquals(-1, PlaybackFallback.nextUntriedIndex(-1, booleanArrayOf(false)))
        assertEquals(-1, PlaybackFallback.nextUntriedIndex(1, booleanArrayOf(false)))
    }
}
