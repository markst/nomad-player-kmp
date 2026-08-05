package dev.markturnip.nomadplayer.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FetchStreamUseCaseTest {

    @Test
    fun invoke_returnsRepositoryStream() = runTest {
        val expected = StreamInfo(title = "Live", url = "https://example.com/live.m3u8")
        val useCase = FetchStreamUseCase(FakeStreamRepository(result = expected))

        assertEquals(expected, useCase())
    }

    @Test
    fun invoke_propagatesRepositoryFailure() = runTest {
        val useCase = FetchStreamUseCase(
            FakeStreamRepository(error = IllegalStateException("offline"))
        )

        val error = assertFailsWith<IllegalStateException> { useCase() }
        assertEquals("offline", error.message)
    }
}

private class FakeStreamRepository(
    private val result: StreamInfo? = null,
    private val error: Throwable? = null,
) : StreamRepository {
    private val _currentStream = MutableStateFlow<StreamInfo?>(null)
    override val currentStream: StateFlow<StreamInfo?> = _currentStream.asStateFlow()

    override suspend fun fetchStream(): StreamInfo {
        error?.let { throw it }
        return requireNotNull(result).also { _currentStream.value = it }
    }
}
