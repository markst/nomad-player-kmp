package dev.markturnip.nomadplayer.presentation.album

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.nomadplayer.domain.AlbumTrack
import dev.markturnip.nomadplayer.media.toQueueItems
import dev.markturnip.streamplayer.QueueState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QueueMatchingTest {
    private fun album(vararg urls: String) = Album("album", "Album", null, null, urls.map { AlbumTrack(it, it) })

    @Test
    fun aQueueBuiltFromTheAlbumMatches() {
        val album = album("a", "b")

        assertTrue(QueueState(album.toQueueItems(), currentIndex = 1).isFor(album))
    }

    @Test
    fun aQueueFromAnotherAlbumDoesNot() {
        val queue = QueueState(album("a", "b").toQueueItems(), currentIndex = 0)

        assertFalse(queue.isFor(album("c", "d")))
        assertFalse(queue.isFor(album("a")))
    }
}
