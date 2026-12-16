package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.nomadplayer.domain.AlbumRepository
import dev.markturnip.nomadplayer.domain.AlbumTrack
import dev.markturnip.nomadplayer.domain.ResolvedTrack

/** [AlbumRepository] backed by the stream resolver, which lists an album's tracks and resolves each one on demand. */
class AlbumRepositoryImpl(
    private val api: ResolverApi,
) : AlbumRepository {
    override suspend fun fetchAlbum(url: String): Album {
        val dto = api.resolve(url)
        val items = dto.items ?: throw ResolverException("This link is not an album")
        return Album(
            url = url,
            title = dto.title ?: url,
            artist = dto.artist,
            artworkUrl = dto.artworkUrl,
            tracks = items.mapIndexed { index, item -> AlbumTrack(url = item.url, title = item.title ?: "Track ${index + 1}") },
        )
    }

    override suspend fun resolveTrack(url: String): ResolvedTrack {
        val dto = api.resolve(url)
        val streamUrl = dto.streamUrl ?: throw ResolverException("No stream found for this track")
        return ResolvedTrack(
            streamUrl = streamUrl,
            title = dto.title,
            artist = dto.artist,
            artworkUrl = dto.artworkUrl,
            duration = dto.duration,
        )
    }
}
