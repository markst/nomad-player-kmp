package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.nomadplayer.domain.AlbumTrack
import dev.markturnip.nomadplayer.domain.LinkRepository
import dev.markturnip.nomadplayer.domain.ResolvedLink
import dev.markturnip.nomadplayer.domain.ResolvedTrack

/** [LinkRepository] backed by the stream resolver, which lists an album's tracks and resolves each one on demand. */
class LinkRepositoryImpl(
    private val api: ResolverApi,
) : LinkRepository {
    override suspend fun resolveLink(url: String): ResolvedLink {
        val dto = api.resolve(url)
        val items = dto.items
        if (items != null) {
            return ResolvedLink.Collection(
                Album(
                    url = url,
                    title = dto.title ?: url,
                    artist = dto.artist,
                    artworkUrl = dto.artworkUrl,
                    tracks = items.mapIndexed { index, item -> AlbumTrack(url = item.url, title = item.title ?: "Track ${index + 1}") },
                ),
            )
        }
        return ResolvedLink.Track(url, dto.toTrack())
    }

    override suspend fun resolveTrack(url: String): ResolvedTrack = api.resolve(url).toTrack()

    private fun ResolverDto.toTrack(): ResolvedTrack =
        ResolvedTrack(
            streamUrl = streamUrl ?: throw ResolverException("No stream found for this link"),
            title = title,
            artist = artist,
            artworkUrl = artworkUrl,
            duration = duration,
        )
}
