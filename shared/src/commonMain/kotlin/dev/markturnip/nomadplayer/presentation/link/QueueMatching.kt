package dev.markturnip.nomadplayer.presentation.link

import dev.markturnip.nomadplayer.domain.QueueEntry
import dev.markturnip.streamplayer.QueueState

/**
 * True when the playing queue was built from [entries]: its items carry the entries' links as ids. The queue may be
 * shorter for a moment after entries are appended, so it only has to match the start.
 */
internal fun QueueState.isFor(entries: List<QueueEntry>): Boolean =
    items.isNotEmpty() && items.size <= entries.size && items.map { it.id } == entries.take(items.size).map { it.url }
