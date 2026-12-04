package com.puremusicplayer.player

/**
 * Invalidates delayed sleep-fade callbacks when playback is resumed, changed, or retimed.
 * All access is made on the service main thread.
 */
internal class SleepFadeGuard {
    private var generation = 0

    fun begin(): Int {
        generation += 1
        return generation
    }

    fun cancel() {
        generation += 1
    }

    fun isCurrent(token: Int): Boolean = token == generation
}
