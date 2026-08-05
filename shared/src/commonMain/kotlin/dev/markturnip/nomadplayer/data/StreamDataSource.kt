package dev.markturnip.nomadplayer.data

/**
 * Abstraction over stream metadata sources (bundled asset today, remote API later).
 */
interface StreamDataSource {
    suspend fun readStream(): StreamDto
}
