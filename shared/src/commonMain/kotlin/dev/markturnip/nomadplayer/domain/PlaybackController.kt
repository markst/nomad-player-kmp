package dev.markturnip.nomadplayer.domain

import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress
import dev.markturnip.streamplayer.QueueState
import kotlinx.coroutines.flow.StateFlow

/**
 * Domain boundary for media playback. Implemented by the media layer
 * ([dev.markturnip.nomadplayer.media.PlayerService]) so that the presentation layer
 * depends only on this interface rather than on the concrete [PlayerService] class.
 */
interface PlaybackController {
    val playbackState: StateFlow<PlaybackState>
    val progress: StateFlow<Progress>

    /** The playing queue and position; null when no queue is playing. */
    val queue: StateFlow<QueueState?>

    /** Why the last queue track could not be resolved; null otherwise. */
    val queueError: StateFlow<String?>

    fun play(stream: StreamInfo)

    /** Plays an album's tracks as a queue, resolving each track's stream just before it plays. */
    fun playAlbum(
        album: Album,
        startIndex: Int = 0,
    )

    fun next()

    fun previous()

    fun jumpTo(index: Int)

    fun resume()

    fun pause()

    fun stop()

    fun seekTo(positionSeconds: Double)

    fun release()
}
