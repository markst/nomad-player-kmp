package dev.markturnip.nomadplayer.presentation.playback.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.markturnip.nomadplayer.media.PlayerService
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.compose.VideoPlayer
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.playback_error
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** Layout slot for the video area; not the stream's intrinsic ratio. */
internal const val PLAYBACK_VIDEO_ASPECT_RATIO = 16f / 9f

/** Video surface plus buffering / error overlays. */
@Composable
fun PlaybackVideoArea(
    playbackState: PlaybackState,
    onToggleControls: () -> Unit,
    modifier: Modifier = Modifier,
    playerService: PlayerService = koinInject(),
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggleControls,
                ),
        contentAlignment = Alignment.Center,
    ) {
        // No fillMaxWidth(): let aspectRatio pick whichever dimension fits (avoids cropping in landscape).
        VideoPlayer(
            player = playerService.player,
            modifier = Modifier.aspectRatio(PLAYBACK_VIDEO_ASPECT_RATIO),
        )

        if (playbackState == PlaybackState.BUFFERING) {
            CircularProgressIndicator(color = Color.White)
        }
        if (playbackState == PlaybackState.ERROR) {
            Text(
                text = stringResource(Res.string.playback_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
