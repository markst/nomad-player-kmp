package dev.markturnip.nomadplayer.media

import dev.markturnip.nomadplayer.domain.LinkRepository
import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.domain.QueueEntry
import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.Progress
import dev.markturnip.streamplayer.QueueItemResolver
import dev.markturnip.streamplayer.QueueState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Owns a [PlatformMediaPlayer] and implements [PlaybackController] so the presentation
 * layer depends on the domain interface rather than this concrete class.
 * Seek scrubbing and other UI state live in Presentation (e.g. PlaybackViewModel).
 */
class PlayerService(
    private val links: LinkRepository,
) : PlaybackController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val player: PlatformMediaPlayer = PlatformMediaPlayer()

    private val _playbackState = MutableStateFlow(PlaybackState.STOPPED)
    override val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _progress = MutableStateFlow(Progress(0.0, 0.0))
    override val progress: StateFlow<Progress> = _progress.asStateFlow()

    private val _queue = MutableStateFlow<QueueState?>(null)
    override val queue: StateFlow<QueueState?> = _queue.asStateFlow()

    private val _queueError = MutableStateFlow<String?>(null)
    override val queueError: StateFlow<String?> = _queueError.asStateFlow()

    init {
        player.subscribeQueue { state -> _queue.value = state }
        player.subscribeState { state -> _playbackState.value = state }
        player.subscribeProgress { p -> _progress.value = p }
    }

    override fun play(stream: StreamInfo) {
        player.playItem(StreamMediaItem(id = stream.url, title = stream.title, url = stream.url))
    }

    override fun playQueue(
        entries: List<QueueEntry>,
        startIndex: Int,
    ) {
        _queueError.value = null
        val resolver =
            QueueItemResolver { item, completion ->
                scope.launch {
                    try {
                        completion(links.resolveTrack(item.id).toQueueItem(), null)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _queueError.value = e.message
                        completion(null, e.message)
                    }
                }
            }
        player.playQueue(entries.toQueueItems(), startIndex, resolver)
    }

    override fun addToQueue(entries: List<QueueEntry>) = player.addToQueue(entries.toQueueItems())

    override fun next() = player.nextItem()

    override fun previous() = player.previousItem()

    override fun jumpTo(index: Int) = player.jumpToItem(index)

    override fun resume() {
        player.play()
    }

    override fun pause() {
        player.pause()
    }

    override fun stop() {
        player.stop()
    }

    override fun seekTo(positionSeconds: Double) {
        player.seekWithPosition(positionSeconds)
    }

    override fun release() {
        player.stop()
    }
}
