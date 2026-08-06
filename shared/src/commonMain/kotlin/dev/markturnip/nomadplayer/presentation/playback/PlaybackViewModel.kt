package dev.markturnip.nomadplayer.presentation.playback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.nomadplayer.domain.StreamSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class PlaybackViewModel(
    private val session: StreamSession,
    private val controller: PlaybackController,
) : ViewModel() {
    private val controlsVisible = MutableStateFlow(true)
    private val scrub = MutableStateFlow(ScrubState())

    val uiState: StateFlow<PlaybackUiState> =
        combine(
            session.current,
            controller.playbackState,
            controller.progress,
            controlsVisible,
            scrub,
        ) { stream, playbackState, progress, visible, scrubState ->
            if (stream == null) {
                PlaybackUiState.MissingStream
            } else {
                val sliderPosition =
                    if (scrubState.isSeeking) {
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
        session.current.value?.let { playStream(it) }
    }

    fun toggleControls() {
        controlsVisible.update { !it }
    }

    fun play() {
        controller.resume()
    }

    fun pause() {
        controller.pause()
    }

    fun stop() {
        controller.stop()
    }

    fun replay() {
        val stream = session.current.value ?: return
        playStream(stream)
    }

    fun onSeekChange(fraction: Float) {
        scrub.value = ScrubState(isSeeking = true, fraction = fraction)
    }

    fun onSeekFinished() {
        val current = scrub.value
        val duration = controller.progress.value.duration
        if (current.isSeeking && duration > 0) {
            controller.seekTo(current.fraction * duration)
        }
        scrub.value = ScrubState(isSeeking = false, fraction = current.fraction)
    }

    override fun onCleared() {
        controller.release()
    }

    // --- Privates ---

    private fun playStream(stream: StreamInfo) {
        controller.play(stream)
    }

    private fun initialUiState(): PlaybackUiState {
        val stream = session.current.value ?: return PlaybackUiState.MissingStream
        return PlaybackUiState.Ready(
            title = stream.title,
            playbackState = controller.playbackState.value,
            progress = controller.progress.value,
            controlsVisible = true,
            sliderPosition = 0f,
        )
    }

    private data class ScrubState(
        val isSeeking: Boolean = false,
        val fraction: Float = 0f,
    )
}
