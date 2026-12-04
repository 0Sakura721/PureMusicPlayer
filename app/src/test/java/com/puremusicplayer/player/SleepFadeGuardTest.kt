package com.puremusicplayer.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepFadeGuardTest {

    @Test
    fun activeFadeRemainsCurrentUntilCancelled() {
        val guard = SleepFadeGuard()
        val token = guard.begin()

        assertTrue(guard.isCurrent(token))
        guard.cancel()
        assertFalse(guard.isCurrent(token))
    }

    @Test
    fun startingANewFadeInvalidatesThePreviousFade() {
        val guard = SleepFadeGuard()
        val oldToken = guard.begin()
        val newToken = guard.begin()

        assertFalse(guard.isCurrent(oldToken))
        assertTrue(guard.isCurrent(newToken))
    }
}
