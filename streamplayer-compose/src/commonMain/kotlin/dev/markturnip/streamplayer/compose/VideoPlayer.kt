package dev.markturnip.streamplayer.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.markturnip.streamplayer.PlatformMediaPlayer

@Composable
expect fun VideoPlayer(
    player: PlatformMediaPlayer,
    modifier: Modifier = Modifier,
)
