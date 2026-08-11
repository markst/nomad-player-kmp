package dev.markturnip.nomadplayer.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.markturnip.nomadplayer.domain.FetchStreamUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.error_fetch_stream_failed
import org.jetbrains.compose.resources.getString

class MainViewModel(
    private val fetchStreamUseCase: FetchStreamUseCase,
) : ViewModel() {
    private val fetchRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MainUiState> =
        fetchRequests
            .transformLatest {
                emit(MainUiState.Loading)
                emit(
                    try {
                        MainUiState.Loaded(fetchStreamUseCase())
                    } catch (e: Exception) {
                        MainUiState.Error(
                            e.message ?: getString(Res.string.error_fetch_stream_failed),
                        )
                    },
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MainUiState.Idle,
            )

    fun fetchStream() {
        fetchRequests.tryEmit(Unit)
    }
}
