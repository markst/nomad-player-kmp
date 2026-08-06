package dev.markturnip.nomadplayer.domain

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FetchStreamUseCaseTest {
    @Test
    fun invoke_returnsRepositoryStream() =
        runTest {
            val expected = StreamInfo(title = "Live", url = "https://example.com/live.m3u8")
            val useCase = FetchStreamUseCase(FakeStreamRepository(result = expected))

            assertEquals(expected, useCase())
        }

    @Test
    fun invoke_propagatesRepositoryFailure() =
        runTest {
            val useCase =
                FetchStreamUseCase(
                    FakeStreamRepository(error = IllegalStateException("offline")),
                )

            val error = assertFailsWith<IllegalStateException> { useCase() }
            assertEquals("offline", error.message)
        }
}

private class FakeStreamRepository(
    private val result: StreamInfo? = null,
    private val error: Throwable? = null,
) : StreamRepository {
    override suspend fun fetchStream(): StreamInfo {
        error?.let { throw it }
        return requireNotNull(result)
    }
}
