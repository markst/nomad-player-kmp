package dev.markturnip.nomadplayer.media

import dev.markturnip.streamplayer.MediaPlayerItem
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.Progress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns a [PlatformMediaPlayer] and exposes playback/progress for UI collection.
 * Seek scrubbing and other UI state live in Presentation (e.g. PlaybackViewModel).
 */
class PlayerService {
    val player: PlatformMediaPlayer = PlatformMediaPlayer()

    private val _playbackState = MutableStateFlow(PlaybackState.STOPPED)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _progress = MutableStateFlow(Progress(0.0, 0.0))
    val progress: StateFlow<Progress> = _progress.asStateFlow()

    init {
        player.subscribeState { state -> _playbackState.value = state }
        player.subscribeProgress { p -> _progress.value = p }
    }

    fun play(item: MediaPlayerItem) {
        player.playItem(item)
    }

    fun resume() {
        player.play()
    }

    fun pause() {
        player.pause()
    }

    fun stop() {
        player.stop()
    }

    fun seekTo(positionSeconds: Double) {
        player.seekWithPosition(positionSeconds)
    }

    fun release() {
        player.stop()
    }
}
