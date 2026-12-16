package dev.markturnip.nomadplayer.presentation.link

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.domain.QueueEntry
import dev.markturnip.nomadplayer.domain.ResolveLinkUseCase
import dev.markturnip.nomadplayer.domain.toEntries
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.error_link_failed
import org.jetbrains.compose.resources.getString

/**
 * A queue built from links. Each link is resolved by the stream resolver: an album adds its tracks, a single track adds
 * one entry. Adding while a queue plays appends to it; otherwise the new entries start playing.
 */
class LinkViewModel(
    private val resolveLink: ResolveLinkUseCase,
    private val controller: PlaybackController,
) : ViewModel() {
    private data class Form(
        val url: String = "",
        val loading: Boolean = false,
        val error: String? = null,
        val entries: List<QueueEntry> = emptyList(),
    )

    private val form = MutableStateFlow(Form())

    val uiState: StateFlow<LinkUiState> =
        combine(
            form,
            controller.queue,
            controller.queueError,
            controller.playbackState,
            controller.progress,
        ) { form, queue, queueError, playbackState, progress ->
            LinkUiState(
                url = form.url,
                loading = form.loading,
                error = form.error ?: queueError,
                entries = form.entries,
                currentIndex = queue?.takeIf { it.isFor(form.entries) }?.currentIndex,
                playbackState = playbackState,
                progress = progress,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LinkUiState(),
        )

    fun onUrlChange(url: String) {
        form.update { it.copy(url = url) }
    }

    /** Resolves the link in the field and adds what it is to the queue. */
    fun add() = add(form.value.url)

    /** Replaces the field with [url] and adds it. */
    fun paste(url: String) {
        form.update { it.copy(url = url.trim()) }
        add(url.trim())
    }

    private fun add(url: String) {
        if (url.isBlank() || form.value.loading) return
        form.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result =
                try {
                    Result.success(resolveLink(url).toEntries())
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            result.onSuccess(::enqueue)
            val message = result.exceptionOrNull()?.let { it.message ?: getString(Res.string.error_link_failed) }
            form.update { it.copy(loading = false, error = message, url = if (message == null) "" else it.url) }
        }
    }

    private fun enqueue(added: List<QueueEntry>) {
        val before = form.value.entries
        val all = before + added
        val playing = uiState.value.currentIndex != null
        form.update { it.copy(entries = all) }
        if (playing) {
            controller.addToQueue(added)
        } else {
            controller.playQueue(all, startIndex = before.size)
        }
    }

    /** Jumps to [index] when the queue is playing, otherwise starts the queue there. */
    fun onTrackClick(index: Int) {
        if (uiState.value.currentIndex != null) {
            controller.jumpTo(index)
        } else {
            controller.playQueue(form.value.entries, index)
        }
    }

    fun clear() {
        controller.stop()
        form.update { it.copy(entries = emptyList(), error = null) }
    }

    fun play() = controller.resume()

    fun pause() = controller.pause()

    fun next() = controller.next()

    fun previous() = controller.previous()

    fun stop() = controller.stop()
}
