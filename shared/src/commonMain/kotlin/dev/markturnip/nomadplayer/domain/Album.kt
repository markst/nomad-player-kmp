package dev.markturnip.nomadplayer.domain

/** A collection of tracks, e.g. a release with several tracks. Tracks are only links until they are resolved. */
data class Album(
    val url: String,
    val title: String,
    val artist: String?,
    val artworkUrl: String?,
    val tracks: List<AlbumTrack>,
)

/** One track of an [Album]. [url] is the track's page, resolved to a stream when it is about to play. */
data class AlbumTrack(
    val url: String,
    val title: String,
)

/** A playable stream for one track. Signed stream URLs expire, so this is resolved just before playing. */
data class ResolvedTrack(
    val streamUrl: String,
    val title: String?,
    val artist: String?,
    val artworkUrl: String?,
    val duration: Double?,
)
