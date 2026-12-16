package dev.markturnip.nomadplayer.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response of the stream resolver (`GET /api/resolve?url=`). A single track has [streamUrl];
 * a Bandcamp album has [items]; a failure has [error]. Every field is optional because the shapes differ.
 */
@Serializable
data class ResolverDto(
    @SerialName("stream_url") val streamUrl: String? = null,
    val title: String? = null,
    val artist: String? = null,
    @SerialName("artwork_url") val artworkUrl: String? = null,
    val duration: Double? = null,
    val items: List<ResolverItemDto>? = null,
    val error: String? = null,
)

@Serializable
data class ResolverItemDto(
    val url: String,
    val title: String? = null,
)
