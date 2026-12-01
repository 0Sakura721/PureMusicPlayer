package com.puremusicplayer.player

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackCompletionPolicyTest {

    @Test
    fun finishCurrentTrackTimerStopsRegardlessOfRepeatMode() {
        PlayMode.values().forEach { mode ->
            assertEquals(
                "$mode must stop when the finish-current-track timer expires",
                TrackCompletionAction.STOP,
                TrackCompletionPolicy.action(
                    mode = mode,
                    sleepFinishTrack = true,
                    isLastTrack = false
                )
            )
        }
    }

    @Test
    fun orderModeStopsOnlyAfterLastTrack() {
        assertEquals(
            TrackCompletionAction.ADVANCE,
            TrackCompletionPolicy.action(PlayMode.ORDER, false, false)
        )
        assertEquals(
            TrackCompletionAction.STOP,
            TrackCompletionPolicy.action(PlayMode.ORDER, false, true)
        )
    }

    @Test
    fun repeatOneRestartsCurrentTrackWhenSleepTimerIsInactive() {
        assertEquals(
            TrackCompletionAction.REPEAT_CURRENT,
            TrackCompletionPolicy.action(PlayMode.REPEAT_ONE, false, false)
        )
    }

    @Test
    fun repeatAllAndShuffleAdvanceWhenSleepTimerIsInactive() {
        listOf(PlayMode.REPEAT_ALL, PlayMode.SHUFFLE).forEach { mode ->
            assertEquals(
                mode.toString(),
                TrackCompletionAction.ADVANCE,
                TrackCompletionPolicy.action(mode, false, false)
            )
        }
    }
}
