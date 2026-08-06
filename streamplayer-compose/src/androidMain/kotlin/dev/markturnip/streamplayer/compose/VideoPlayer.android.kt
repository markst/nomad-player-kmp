package dev.markturnip.streamplayer.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.videoView

/**
 * Hosts the player's [SurfaceView] via [AndroidView].
 *
 * The surface fills its bounds with no letterboxing; callers size the layout slot
 * (e.g. a fixed 16:9). Prefer Media3 Compose ContentFrame (Fit) if we need
 * content-scale / shutter without stretching non-matching streams.
 */
@Composable
actual fun VideoPlayer(
    player: PlatformMediaPlayer,
    modifier: Modifier,
) {
    val videoView = remember(player) { player.videoView() }
    AndroidView(
        factory = { videoView.platformView },
        modifier = modifier,
    )
}
