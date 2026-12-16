package dev.markturnip.nomadplayer.domain

/** What a link resolves to: one playable track, or an album whose tracks are links of their own. */
sealed interface ResolvedLink {
    data class Track(
        val url: String,
        val track: ResolvedTrack,
    ) : ResolvedLink

    data class Collection(
        val album: Album,
    ) : ResolvedLink
}

/**
 * One row of the play queue. [url] is the link resolved to a stream when the entry is about to play;
 * [group] is the album it came from, or null for a track added on its own.
 */
data class QueueEntry(
    val url: String,
    val title: String,
    val artist: String?,
    val artworkUrl: String?,
    val group: String?,
)

fun ResolvedLink.toEntries(): List<QueueEntry> =
    when (this) {
        is ResolvedLink.Track ->
            listOf(
                QueueEntry(
                    url = url,
                    title = track.title ?: url,
                    artist = track.artist,
                    artworkUrl = track.artworkUrl,
                    group = null,
                ),
            )
        is ResolvedLink.Collection ->
            album.tracks.map {
                QueueEntry(url = it.url, title = it.title, artist = album.artist, artworkUrl = album.artworkUrl, group = album.title)
            }
    }
