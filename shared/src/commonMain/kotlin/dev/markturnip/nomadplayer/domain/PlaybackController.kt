package dev.markturnip.nomadplayer.domain

import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress
import kotlinx.coroutines.flow.StateFlow

/**
 * Domain boundary for media playback. Implemented by the media layer
 * ([dev.markturnip.nomadplayer.media.PlayerService]) so that the presentation layer
 * depends only on this interface rather than on the concrete [PlayerService] class.
 */
interface PlaybackController {
    val playbackState: StateFlow<PlaybackState>
    val progress: StateFlow<Progress>

    fun play(stream: StreamInfo)

    fun resume()

    fun pause()

    fun stop()

    fun seekTo(positionSeconds: Double)

    fun release()
}
