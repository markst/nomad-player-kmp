package dev.markturnip.nomadplayer.media

import dev.markturnip.streamplayer.MediaPlayerItem

/**
 * App-side [MediaPlayerItem] for a single stream URL.
 *
 * Used when handing playback off to [dev.markturnip.streamplayer.PlatformMediaPlayer]
 * via [PlayerService.play]. Keeps stream metadata in the app layer rather than
 * constructing anonymous [MediaPlayerItem]s in UI code.
 */
data class StreamMediaItem(
    override val id: String,
    override val title: String,
    override val artist: String? = null,
    override val url: String,
    override val isLive: Boolean = false,
    override val artworkUrl: String? = null,
) : MediaPlayerItem
