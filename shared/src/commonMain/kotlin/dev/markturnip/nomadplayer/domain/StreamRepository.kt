package dev.markturnip.nomadplayer.domain

interface StreamRepository {
    suspend fun fetchStream(): StreamInfo
}
