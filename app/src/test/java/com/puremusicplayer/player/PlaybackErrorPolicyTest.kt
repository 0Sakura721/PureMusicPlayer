package com.puremusicplayer.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackErrorPolicyTest {

    @Test
    fun errorInvalidatesPlayerAndClearsStalePlaybackState() {
        val transition = PlaybackErrorPolicy.afterError()

        assertFalse(transition.prepared)
        assertFalse(transition.isPlaying)
        assertEquals(0, transition.progressMs)
        assertEquals(0, transition.durationMs)
    }

    @Test
    fun errorIsConsumedInsteadOfForwardedAsTrackCompletion() {
        assertTrue(PlaybackErrorPolicy.afterError().consumeError)
    }
}
