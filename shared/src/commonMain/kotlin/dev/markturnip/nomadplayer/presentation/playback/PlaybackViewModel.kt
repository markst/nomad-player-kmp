package dev.markturnip.nomadplayer.presentation.playback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.markturnip.nomadplayer.domain.StreamRepository
import dev.markturnip.nomadplayer.media.PlayerService
import dev.markturnip.nomadplayer.media.StreamMediaItem
import dev.markturnip.streamplayer.PlatformMediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class PlaybackViewModel(
    private val repository: StreamRepository,
    private val playerService: PlayerService,
) : ViewModel() {

    val player: PlatformMediaPlayer
        get() = playerService.player

    private val controlsVisible = MutableStateFlow(true)
    private val scrub = MutableStateFlow(ScrubState())

    val uiState: StateFlow<PlaybackUiState> = combine(
        repository.currentStream,
        playerService.playbackState,
        playerService.progress,
        controlsVisible,
        scrub,
    ) { stream, playbackState, progress, visible, scrubState ->
        if (stream == null) {
            PlaybackUiState.MissingStream
        } else {
            val sliderPosition = if (scrubState.isSeeking) {
                scrubState.fraction
            } else if (progress.duration > 0) {
                (progress.elapsed / progress.duration).toFloat().coerceIn(0f, 1f)
            } else {
                0f
            }
            PlaybackUiState.Ready(
                title = stream.title,
                playbackState = playbackState,
                progress = progress,
                controlsVisible = visible,
                sliderPosition = sliderPosition,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = initialUiState(),
    )

    init {
        repository.currentStream.value?.let { playStream(it.title, it.url) }
    }

    fun toggleControls() {
        controlsVisible.update { !it }
    }

    fun play() {
        playerService.resume()
    }

    fun pause() {
        playerService.pause()
    }

    fun replay() {
        val stream = repository.currentStream.value ?: return
        playStream(stream.title, stream.url)
    }

    fun onSeekChange(fraction: Float) {
        scrub.value = ScrubState(isSeeking = true, fraction = fraction)
    }

    fun onSeekFinished() {
        val current = scrub.value
        val duration = playerService.progress.value.duration
        if (current.isSeeking && duration > 0) {
            playerService.seekTo(current.fraction * duration)
        }
        scrub.value = ScrubState(isSeeking = false, fraction = current.fraction)
    }

    fun stop() {
        playerService.stop()
    }

    override fun onCleared() {
        playerService.release()
    }

    private fun playStream(title: String, url: String) {
        playerService.play(StreamMediaItem(id = url, title = title, url = url))
    }

    private fun initialUiState(): PlaybackUiState {
        val stream = repository.currentStream.value ?: return PlaybackUiState.MissingStream
        return PlaybackUiState.Ready(
            title = stream.title,
            playbackState = playerService.playbackState.value,
            progress = playerService.progress.value,
            controlsVisible = true,
            sliderPosition = 0f,
        )
    }

    private data class ScrubState(
        val isSeeking: Boolean = false,
        val fraction: Float = 0f,
    )
}
