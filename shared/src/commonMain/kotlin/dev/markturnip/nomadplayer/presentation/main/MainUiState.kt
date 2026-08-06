package dev.markturnip.nomadplayer.presentation.main

import dev.markturnip.nomadplayer.domain.StreamInfo

sealed interface MainUiState {
    data object Idle : MainUiState

    data object Loading : MainUiState

    data class Loaded(
        val stream: StreamInfo,
    ) : MainUiState

    data class Error(
        val message: String,
    ) : MainUiState
}
