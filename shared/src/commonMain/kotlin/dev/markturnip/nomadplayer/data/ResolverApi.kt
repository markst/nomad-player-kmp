package dev.markturnip.nomadplayer.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

class ResolverException(
    message: String,
) : Exception(message)

class ResolverApi(
    private val client: HttpClient,
    private val endpoint: String = DEFAULT_ENDPOINT,
) {
    suspend fun resolve(url: String): ResolverDto {
        val response = client.get(endpoint) { parameter("url", url) }
        val dto: ResolverDto =
            try {
                response.body()
            } catch (e: Exception) {
                throw ResolverException("Unexpected response from the resolver (${response.status.value})")
            }
        if (!response.status.isSuccess()) {
            throw ResolverException(dto.error ?: "Resolver failed (${response.status.value})")
        }
        return dto
    }

    companion object {
        const val DEFAULT_ENDPOINT = "https://nts-stream-resolver.vercel.app/api/resolve"
    }
}
