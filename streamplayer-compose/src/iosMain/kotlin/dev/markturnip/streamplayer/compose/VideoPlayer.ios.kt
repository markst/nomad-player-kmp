package dev.markturnip.streamplayer.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.videoView

@Composable
actual fun VideoPlayer(player: PlatformMediaPlayer, modifier: Modifier) {
    val videoView = remember(player) { player.videoView() }
    UIKitView(
        factory = { videoView.platformView },
        modifier = modifier
    )
}
