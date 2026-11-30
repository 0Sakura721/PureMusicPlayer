package com.puremusicplayer.player

/**
 * Selects the next playlist index that has not yet failed during one playback attempt.
 */
internal object PlaybackFallback {
    /**
     * Searches forward from [currentIndex], wrapping once through the playlist.
     *
     * @return the next untried index, or -1 when every index has been attempted.
     */
    fun nextUntriedIndex(currentIndex: Int, attempted: BooleanArray): Int {
        if (attempted.isEmpty() || currentIndex !in attempted.indices) return -1

        for (offset in 1..attempted.size) {
            val candidate = (currentIndex + offset) % attempted.size
            if (!attempted[candidate]) return candidate
        }
        return -1
    }
}
