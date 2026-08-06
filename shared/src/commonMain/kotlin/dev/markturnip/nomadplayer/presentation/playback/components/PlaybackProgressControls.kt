package dev.markturnip.nomadplayer.presentation.playback.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.markturnip.nomadplayer.utils.formatSeconds
import dev.markturnip.streamplayer.Progress

/**
 * Extra clearance from the true screen edges for the seek slider. Keeping the slider's
 * hit area clear of the zone lets the system gesture win when a swipe starts there.
 */
private val EdgeGestureGuardWidth = 24.dp

@Composable
fun PlaybackProgressControls(
    visible: Boolean,
    progress: Progress,
    seekPosition: Float,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (progress.duration <= 0) return

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "progressControlsAlpha",
    )

    val sliderColors =
        SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.White,
            inactiveTrackColor = Color.White.copy(alpha = 0.3f),
            disabledThumbColor = Color.White.copy(alpha = 0.38f),
            disabledActiveTrackColor = Color.White.copy(alpha = 0.38f),
            disabledInactiveTrackColor = Color.White.copy(alpha = 0.12f),
        )

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer { this.alpha = alpha },
    ) {
        Slider(
            value = seekPosition,
            onValueChange = onSeekChange,
            onValueChangeFinished = onSeekFinished,
            enabled = visible,
            colors = sliderColors,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EdgeGestureGuardWidth),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatSeconds(progress.elapsed),
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = formatSeconds(progress.duration),
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
