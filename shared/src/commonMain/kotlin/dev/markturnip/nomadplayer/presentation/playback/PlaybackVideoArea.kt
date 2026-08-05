package dev.markturnip.nomadplayer.presentation.playback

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
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.streamplayer.PlatformMediaPlayer
import dev.markturnip.streamplayer.compose.VideoPlayer
import nomad_player_kmp.shared.generated.resources.Res
import nomad_player_kmp.shared.generated.resources.playback_error
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaybackVideoArea(
    player: PlatformMediaPlayer,
    playbackState: PlaybackState,
    onToggleControls: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleControls
            ),
        contentAlignment = Alignment.Center
    ) {
        VideoPlayer(
            player = player,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )

        if (playbackState == PlaybackState.BUFFERING) {
            CircularProgressIndicator(color = Color.White)
        }
        if (playbackState == PlaybackState.ERROR) {
            Text(
                text = stringResource(Res.string.playback_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
