package dev.markturnip.nomadplayer.domain

interface AlbumRepository {
    /** The track list of an album link. */
    suspend fun fetchAlbum(url: String): Album

    /** A playable stream for one track link. */
    suspend fun resolveTrack(url: String): ResolvedTrack
}
