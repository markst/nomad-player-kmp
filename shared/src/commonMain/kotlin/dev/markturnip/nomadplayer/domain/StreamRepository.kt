package dev.markturnip.nomadplayer.domain

import kotlinx.coroutines.flow.StateFlow

interface StreamRepository {
    /** In-memory cache of the last fetched stream — single source of truth for UI. */
    val currentStream: StateFlow<StreamInfo?>

    suspend fun fetchStream(): StreamInfo
}
