package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.nomadplayer.domain.StreamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Data-layer [StreamRepository]: loads stream metadata via [StreamDataSource],
 * maps [StreamDto] → [StreamInfo], and caches the result in [currentStream].
 *
 * [currentStream] is the in-app single source of truth after a successful fetch
 * (e.g. Playback reads from here instead of nav args).
 */
class StreamRepositoryImpl(
    private val localDataSource: StreamDataSource
) : StreamRepository {

    private val _currentStream = MutableStateFlow<StreamInfo?>(null)
    override val currentStream: StateFlow<StreamInfo?> = _currentStream.asStateFlow()

    override suspend fun fetchStream(): StreamInfo {
        val dto = localDataSource.readStream()
        // DTO uses `uri`; domain model exposes `url`.
        return StreamInfo(title = dto.title, url = dto.uri).also {
            _currentStream.value = it
        }
    }
}
