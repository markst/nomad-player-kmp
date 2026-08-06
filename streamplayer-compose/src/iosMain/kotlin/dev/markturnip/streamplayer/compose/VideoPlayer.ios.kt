package dev.markturnip.streamplayer.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.videoView

@Composable
actual fun VideoPlayer(
    player: PlatformMediaPlayer,
    modifier: Modifier,
) {
    val videoView = remember(player) { player.videoView() }
    UIKitView(
        factory = { videoView.platformView },
        modifier = modifier,
        // The player layer has no gesture recognizers of its own; with the default
        // Cooperative interop mode, stationary touches (plain taps) are handed
        // exclusively to it and swallowed, so tap-to-toggle-controls would only work
        // outside its bounds. Disable native touch interception so Compose's
        // clickable on the surrounding Box always sees the tap.
        properties = UIKitInteropProperties(interactionMode = null),
    )
}
