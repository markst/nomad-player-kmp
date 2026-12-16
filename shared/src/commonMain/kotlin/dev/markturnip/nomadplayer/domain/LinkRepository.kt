package dev.markturnip.nomadplayer.domain

interface LinkRepository {
    /** What a link is: a single track, or an album with its track list. */
    suspend fun resolveLink(url: String): ResolvedLink

    /** A playable stream for one track link. */
    suspend fun resolveTrack(url: String): ResolvedTrack
}
