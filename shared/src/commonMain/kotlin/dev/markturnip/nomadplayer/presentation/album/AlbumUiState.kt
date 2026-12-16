package dev.markturnip.nomadplayer.presentation.album

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress

data class AlbumUiState(
    val url: String = "",
    val loading: Boolean = false,
    val album: Album? = null,
    val error: String? = null,
    /** Index of the playing track in [Album.tracks]; null when no queue is playing. */
    val currentIndex: Int? = null,
    val playbackState: PlaybackState = PlaybackState.STOPPED,
    val progress: Progress = Progress(0.0, 0.0),
)
