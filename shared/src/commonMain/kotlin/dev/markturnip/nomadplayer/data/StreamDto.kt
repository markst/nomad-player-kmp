package dev.markturnip.nomadplayer.data

import kotlinx.serialization.Serializable

@Serializable
data class StreamDto(
    val uri: String,
    val title: String,
)
