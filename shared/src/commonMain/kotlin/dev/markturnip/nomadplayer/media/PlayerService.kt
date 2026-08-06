package dev.markturnip.nomadplayer.media

import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns a [PlatformMediaPlayer] and implements [PlaybackController] so the presentation
 * layer depends on the domain interface rather than this concrete class.
 * Seek scrubbing and other UI state live in Presentation (e.g. PlaybackViewModel).
 */
class PlayerService : PlaybackController {
    val player: PlatformMediaPlayer = PlatformMediaPlayer()

    private val _playbackState = MutableStateFlow(PlaybackState.STOPPED)
    override val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _progress = MutableStateFlow(Progress(0.0, 0.0))
    override val progress: StateFlow<Progress> = _progress.asStateFlow()

    init {
        player.subscribeState { state -> _playbackState.value = state }
        player.subscribeProgress { p -> _progress.value = p }
    }

    override fun play(stream: StreamInfo) {
        player.playItem(StreamMediaItem(id = stream.url, title = stream.title, url = stream.url))
    }

    override fun resume() {
        player.play()
    }

    override fun pause() {
        player.pause()
    }

    override fun stop() {
        player.stop()
    }

    override fun seekTo(positionSeconds: Double) {
        player.seekWithPosition(positionSeconds)
    }

    override fun release() {
        player.stop()
    }
}
