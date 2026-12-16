package dev.markturnip.nomadplayer.domain

class FetchAlbumUseCase(
    private val repository: AlbumRepository,
) {
    suspend operator fun invoke(url: String): Album = repository.fetchAlbum(url.trim())
}
