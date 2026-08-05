package dev.markturnip.nomadplayer.presentation.playback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.streamplayer.PlaybackState
import nomad_player_kmp.shared.generated.resources.Res
import nomad_player_kmp.shared.generated.resources.cd_pause
import nomad_player_kmp.shared.generated.resources.cd_play
import nomad_player_kmp.shared.generated.resources.cd_replay
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaybackTransportControls(
    playbackState: PlaybackState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        when (playbackState) {
            PlaybackState.PLAYING -> IconButton(onClick = onPause) {
                Icon(
                    imageVector = AppIcons.Pause,
                    contentDescription = stringResource(Res.string.cd_pause),
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            PlaybackState.PAUSED -> IconButton(onClick = onPlay) {
                Icon(
                    imageVector = AppIcons.Play,
                    contentDescription = stringResource(Res.string.cd_play),
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            PlaybackState.STOPPED -> IconButton(onClick = onReplay) {
                Icon(
                    imageVector = AppIcons.Replay,
                    contentDescription = stringResource(Res.string.cd_replay),
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            else -> IconButton(onClick = {}, enabled = false) {
                Icon(
                    imageVector = AppIcons.Play,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
