package com.puremusicplayer.player

/**
 * State transition for an asynchronous MediaPlayer error.
 *
 * MediaPlayer enters its Error state after reporting an asynchronous failure. The service
 * must invalidate its prepared flag and consume the callback so it is not treated as a
 * normal end-of-track event.
 */
internal data class PlaybackErrorTransition(
    val prepared: Boolean,
    val isPlaying: Boolean,
    val progressMs: Int,
    val durationMs: Int,
    val consumeError: Boolean
)

internal object PlaybackErrorPolicy {
    fun afterError() = PlaybackErrorTransition(
        prepared = false,
        isPlaying = false,
        progressMs = 0,
        durationMs = 0,
        consumeError = true
    )
}
