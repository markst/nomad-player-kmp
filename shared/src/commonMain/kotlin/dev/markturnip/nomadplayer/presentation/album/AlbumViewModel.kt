package dev.markturnip.nomadplayer.presentation.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.nomadplayer.domain.FetchAlbumUseCase
import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.isDebug
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.error_album_failed
import org.jetbrains.compose.resources.getString

class AlbumViewModel(
    private val fetchAlbum: FetchAlbumUseCase,
    private val controller: PlaybackController,
) : ViewModel() {
    private data class Form(
        val url: String,
        val loading: Boolean = false,
        val album: Album? = null,
        val error: String? = null,
    )

    private val form = MutableStateFlow(Form(url = if (isDebug) SAMPLE_ALBUM_URL else ""))

    val uiState: StateFlow<AlbumUiState> =
        combine(
            form,
            controller.queue,
            controller.queueError,
            controller.playbackState,
            controller.progress,
        ) { form, queue, queueError, playbackState, progress ->
            val album = form.album
            AlbumUiState(
                url = form.url,
                loading = form.loading,
                album = album,
                error = form.error ?: queueError,
                currentIndex = queue?.takeIf { album != null && it.isFor(album) }?.currentIndex,
                playbackState = playbackState,
                progress = progress,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AlbumUiState(url = form.value.url),
        )

    fun onUrlChange(url: String) {
        form.update { it.copy(url = url) }
    }

    fun load() {
        val url = form.value.url
        if (url.isBlank() || form.value.loading) return
        form.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result =
                try {
                    Result.success(fetchAlbum(url))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            val message = result.exceptionOrNull()?.let { it.message ?: getString(Res.string.error_album_failed) }
            form.update { it.copy(loading = false, album = result.getOrNull() ?: it.album, error = message) }
        }
    }

    /** Starts the album at [index], or jumps there when the album is already playing. */
    fun onTrackClick(index: Int) {
        val album = form.value.album ?: return
        if (uiState.value.currentIndex != null) {
            controller.jumpTo(index)
        } else {
            controller.playAlbum(album, index)
        }
    }

    fun play() = controller.resume()

    fun pause() = controller.pause()

    fun next() = controller.next()

    fun previous() = controller.previous()

    fun stop() = controller.stop()

    private companion object {
        const val SAMPLE_ALBUM_URL = "https://boardsofcanada.bandcamp.com/album/music-has-the-right-to-children"
    }
}
