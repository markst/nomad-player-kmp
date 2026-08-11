package dev.markturnip.nomadplayer.data

import kotlinx.serialization.json.Json
import dev.markturnip.nomadplayer.shared.generated.resources.Res

/**
 * Reads stream metadata from bundled Compose resources (`files/payload.json`).
 * Local stand-in for a remote catalog/API via [StreamDataSource].
 */
class StreamLocalDataSource : StreamDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun readStream(): StreamDto {
        val bytes = Res.readBytes("files/payload.json")
        return json.decodeFromString(StreamDto.serializer(), bytes.decodeToString())
    }
}
