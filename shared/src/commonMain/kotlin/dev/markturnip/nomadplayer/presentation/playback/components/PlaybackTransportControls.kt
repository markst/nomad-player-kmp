package dev.markturnip.nomadplayer.presentation.playback.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.cd_pause
import dev.markturnip.nomadplayer.shared.generated.resources.cd_play
import dev.markturnip.nomadplayer.shared.generated.resources.cd_replay
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaybackTransportControls(
    visible: Boolean,
    playbackState: PlaybackState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "transportControlsAlpha",
    )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer { this.alpha = alpha },
        horizontalArrangement = Arrangement.Center,
    ) {
        when (playbackState) {
            PlaybackState.PLAYING ->
                IconButton(onClick = onPause, enabled = visible) {
                    Icon(
                        imageVector = AppIcons.Pause,
                        contentDescription = stringResource(Res.string.cd_pause),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            PlaybackState.PAUSED ->
                IconButton(onClick = onPlay, enabled = visible) {
                    Icon(
                        imageVector = AppIcons.Play,
                        contentDescription = stringResource(Res.string.cd_play),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            PlaybackState.STOPPED ->
                IconButton(onClick = onReplay, enabled = visible) {
                    Icon(
                        imageVector = AppIcons.Replay,
                        contentDescription = stringResource(Res.string.cd_replay),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            else ->
                IconButton(onClick = {}, enabled = false) {
                    Icon(
                        imageVector = AppIcons.Play,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp),
                    )
                }
        }
    }
}
