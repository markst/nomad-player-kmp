package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.StreamInfo
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StreamRepositoryImplTest {

    @Test
    fun fetchStream_mapsDtoAndCachesCurrentStream() = runTest {
        val dataSource = FakeStreamDataSource(StreamDto(uri = "https://example.com/a.m3u8", title = "Alpha"))
        val repository = StreamRepositoryImpl(dataSource)

        assertNull(repository.currentStream.value)

        val stream = repository.fetchStream()

        assertEquals(StreamInfo(title = "Alpha", url = "https://example.com/a.m3u8"), stream)
        assertEquals(stream, repository.currentStream.value)
    }

    @Test
    fun fetchStream_updatesCacheOnSubsequentFetch() = runTest {
        val dataSource = FakeStreamDataSource(StreamDto(uri = "https://example.com/a.m3u8", title = "Alpha"))
        val repository = StreamRepositoryImpl(dataSource)

        repository.fetchStream()
        dataSource.dto = StreamDto(uri = "https://example.com/b.m3u8", title = "Beta")
        val second = repository.fetchStream()

        assertEquals(StreamInfo(title = "Beta", url = "https://example.com/b.m3u8"), second)
        assertEquals(second, repository.currentStream.value)
    }
}

private class FakeStreamDataSource(
    var dto: StreamDto
) : StreamDataSource {
    override suspend fun readStream(): StreamDto = dto
}
