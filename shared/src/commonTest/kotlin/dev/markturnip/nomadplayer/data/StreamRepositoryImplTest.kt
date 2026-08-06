package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.nomadplayer.domain.StreamSession
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StreamRepositoryImplTest {
    @Test
    fun fetchStream_mapsDtoAndCachesCurrentStream() =
        runTest {
            val session = StreamSession()
            val dataSource = FakeStreamDataSource(StreamDto(uri = "https://example.com/a.m3u8", title = "Alpha"))
            val repository = StreamRepositoryImpl(dataSource, session)

            assertNull(session.current.value)

            val stream = repository.fetchStream()

            assertEquals(StreamInfo(title = "Alpha", url = "https://example.com/a.m3u8"), stream)
            assertEquals(stream, session.current.value)
        }

    @Test
    fun fetchStream_updatesCacheOnSubsequentFetch() =
        runTest {
            val session = StreamSession()
            val dataSource = FakeStreamDataSource(StreamDto(uri = "https://example.com/a.m3u8", title = "Alpha"))
            val repository = StreamRepositoryImpl(dataSource, session)

            repository.fetchStream()
            dataSource.dto = StreamDto(uri = "https://example.com/b.m3u8", title = "Beta")
            val second = repository.fetchStream()

            assertEquals(StreamInfo(title = "Beta", url = "https://example.com/b.m3u8"), second)
            assertEquals(second, session.current.value)
        }
}

private class FakeStreamDataSource(
    var dto: StreamDto,
) : StreamDataSource {
    override suspend fun readStream(): StreamDto = dto
}
