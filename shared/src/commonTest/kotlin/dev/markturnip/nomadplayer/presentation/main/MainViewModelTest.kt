package dev.markturnip.nomadplayer.presentation.main

import dev.markturnip.nomadplayer.domain.FetchStreamUseCase
import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.nomadplayer.domain.StreamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchStream_emitsLoadedOnSuccess() = runTest {
        val stream = StreamInfo(title = "Alpha", url = "https://example.com/a.m3u8")
        val viewModel = MainViewModel(FetchStreamUseCase(FakeStreamRepository(result = stream)))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.fetchStream()

        val state = assertIs<MainUiState.Loaded>(viewModel.uiState.value)
        assertEquals(stream, state.stream)
    }

    @Test
    fun fetchStream_emitsErrorOnFailure() = runTest {
        val viewModel = MainViewModel(
            FetchStreamUseCase(FakeStreamRepository(error = RuntimeException("boom")))
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.fetchStream()

        val state = assertIs<MainUiState.Error>(viewModel.uiState.value)
        assertEquals("boom", state.message)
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
