package dev.markturnip.nomadplayer.presentation.link

import dev.markturnip.nomadplayer.domain.QueueEntry
import dev.markturnip.nomadplayer.media.toQueueItems
import dev.markturnip.streamplayer.QueueState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QueueMatchingTest {
    private fun entries(vararg urls: String) = urls.map { QueueEntry(it, it, null, null, null) }

    @Test
    fun aQueueBuiltFromTheEntriesMatches() {
        val entries = entries("a", "b")

        assertTrue(QueueState(entries.toQueueItems(), currentIndex = 1).isFor(entries))
    }

    @Test
    fun aQueueStillMatchesWhileEntriesAreBeingAppended() {
        val queue = QueueState(entries("a", "b").toQueueItems(), currentIndex = 0)

        assertTrue(queue.isFor(entries("a", "b", "c")))
    }

    @Test
    fun aQueueFromOtherEntriesDoesNot() {
        val queue = QueueState(entries("a", "b").toQueueItems(), currentIndex = 0)

        assertFalse(queue.isFor(entries("c", "d")))
        assertFalse(queue.isFor(entries("a")))
        assertFalse(queue.isFor(emptyList()))
    }
}
