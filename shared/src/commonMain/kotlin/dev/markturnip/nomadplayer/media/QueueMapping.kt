package dev.markturnip.nomadplayer.media

import dev.markturnip.nomadplayer.domain.QueueEntry
import dev.markturnip.nomadplayer.domain.ResolvedTrack
import dev.markturnip.streamplayer.QueueItem
import dev.markturnip.streamplayer.ResolvedQueueItem

/** The entry's link is the item id, handed back when the item is about to play. */
fun List<QueueEntry>.toQueueItems(): List<QueueItem> =
    map { QueueItem(id = it.url, title = it.title, artist = it.artist, artworkUrl = it.artworkUrl, duration = null) }

fun ResolvedTrack.toQueueItem(): ResolvedQueueItem =
    ResolvedQueueItem(url = streamUrl, title = title, artist = artist, artworkUrl = artworkUrl)
