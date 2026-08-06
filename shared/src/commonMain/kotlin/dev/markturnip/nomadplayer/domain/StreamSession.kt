package dev.markturnip.nomadplayer.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory cache of the most recently fetched stream. Registered as a Koin singleton
 * so both the data layer ([dev.markturnip.nomadplayer.data.StreamRepositoryImpl]) and
 * the presentation layer ([dev.markturnip.nomadplayer.presentation.playback.PlaybackViewModel])
 * share the same instance without coupling them to each other.
 */
class StreamSession {
    private val _current = MutableStateFlow<StreamInfo?>(null)
    val current: StateFlow<StreamInfo?> = _current.asStateFlow()

    internal fun update(stream: StreamInfo) {
        _current.value = stream
    }
}
