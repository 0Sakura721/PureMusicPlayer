package com.puremusicplayer.player

/** The action to take after the current track reaches its natural end. */
internal enum class TrackCompletionAction {
    STOP,
    REPEAT_CURRENT,
    ADVANCE
}

/**
 * Keeps end-of-track behavior independent from Android MediaPlayer state.
 * The "finish current track" sleep timer takes precedence over every repeat mode.
 */
internal object TrackCompletionPolicy {
    fun action(
        mode: PlayMode,
        sleepFinishTrack: Boolean,
        isLastTrack: Boolean
    ): TrackCompletionAction {
        if (sleepFinishTrack) return TrackCompletionAction.STOP

        return when (mode) {
            PlayMode.REPEAT_ONE -> TrackCompletionAction.REPEAT_CURRENT
            PlayMode.ORDER ->
                if (isLastTrack) TrackCompletionAction.STOP else TrackCompletionAction.ADVANCE
            PlayMode.SHUFFLE, PlayMode.REPEAT_ALL -> TrackCompletionAction.ADVANCE
        }
    }
}
