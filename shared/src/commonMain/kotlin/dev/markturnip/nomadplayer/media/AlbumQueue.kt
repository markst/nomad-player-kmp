package dev.markturnip.nomadplayer.media

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.nomadplayer.domain.ResolvedTrack
import dev.markturnip.streamplayer.QueueItem
import dev.markturnip.streamplayer.ResolvedQueueItem

/** The album's tracks as queue items; the track link is the item id, handed back when the item is about to play. */
fun Album.toQueueItems(): List<QueueItem> =
    tracks.map { track ->
        QueueItem(id = track.url, title = track.title, artist = artist, artworkUrl = artworkUrl, duration = null)
    }

fun ResolvedTrack.toQueueItem(): ResolvedQueueItem =
    ResolvedQueueItem(url = streamUrl, title = title, artist = artist, artworkUrl = artworkUrl)
