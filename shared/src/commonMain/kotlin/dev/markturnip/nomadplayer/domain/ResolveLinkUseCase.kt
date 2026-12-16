package dev.markturnip.nomadplayer.domain

class ResolveLinkUseCase(
    private val repository: LinkRepository,
) {
    suspend operator fun invoke(url: String): ResolvedLink = repository.resolveLink(url.trim())
}
