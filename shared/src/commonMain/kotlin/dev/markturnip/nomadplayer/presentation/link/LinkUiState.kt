package dev.markturnip.nomadplayer.presentation.link

import dev.markturnip.nomadplayer.domain.QueueEntry
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress

data class LinkUiState(
    val url: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    /** Everything added so far, in play order. */
    val entries: List<QueueEntry> = emptyList(),
    /** Index of the playing entry; null when no queue is playing. */
    val currentIndex: Int? = null,
    val playbackState: PlaybackState = PlaybackState.STOPPED,
    val progress: Progress = Progress(0.0, 0.0),
)
