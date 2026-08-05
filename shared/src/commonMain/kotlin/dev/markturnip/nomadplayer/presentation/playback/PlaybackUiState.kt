package dev.markturnip.nomadplayer.presentation.playback

import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress

sealed interface PlaybackUiState {
    data object MissingStream : PlaybackUiState

    data class Ready(
        val title: String,
        val playbackState: PlaybackState,
        val progress: Progress,
        val controlsVisible: Boolean,
        val sliderPosition: Float,
    ) : PlaybackUiState
}
