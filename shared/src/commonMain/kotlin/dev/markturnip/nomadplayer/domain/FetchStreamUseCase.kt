package dev.markturnip.nomadplayer.domain

class FetchStreamUseCase(
    private val repository: StreamRepository,
) {
    suspend operator fun invoke(): StreamInfo = repository.fetchStream()
}
