package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.nomadplayer.domain.StreamRepository
import dev.markturnip.nomadplayer.domain.StreamSession
import kotlinx.coroutines.delay
import kotlin.time.Duration

/**
 * Data-layer [StreamRepository]: loads stream metadata via [StreamDataSource],
 * maps [StreamDto] → [StreamInfo], and writes the result to [StreamSession].
 *
 * [fetchDelay] is an optional artificial delay injected at the DI layer (non-null in
 * debug builds) to keep the loading UI visible during development without coupling
 * this class to any platform-specific [isDebug] check.
 */
class StreamRepositoryImpl(
    private val localDataSource: StreamDataSource,
    private val session: StreamSession,
    private val fetchDelay: Duration? = null,
) : StreamRepository {
    override suspend fun fetchStream(): StreamInfo {
        fetchDelay?.let { delay(it) }
        val dto = localDataSource.readStream()
        // DTO uses `uri`; domain model exposes `url`.
        return StreamInfo(title = dto.title, url = dto.uri).also { session.update(it) }
    }
}
