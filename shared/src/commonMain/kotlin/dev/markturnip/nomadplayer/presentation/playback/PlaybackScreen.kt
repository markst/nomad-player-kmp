package dev.markturnip.nomadplayer.presentation.playback

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.markturnip.nomadplayer.presentation.playback.components.PlaybackProgressControls
import dev.markturnip.nomadplayer.presentation.playback.components.PlaybackTransportControls
import dev.markturnip.nomadplayer.presentation.playback.components.PlaybackVideoArea
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.cd_back
import dev.markturnip.nomadplayer.shared.generated.resources.no_stream_loaded
import dev.markturnip.nomadplayer.shared.generated.resources.playback_title_fallback
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackScreen(
    onBack: () -> Unit,
    showTopBar: Boolean = true,
    viewModel: PlaybackViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val title =
        when (val state = uiState) {
            is PlaybackUiState.Ready -> state.title
            PlaybackUiState.MissingStream -> stringResource(Res.string.playback_title_fallback)
        }
    val controlsVisible =
        when (val state = uiState) {
            is PlaybackUiState.Ready -> state.controlsVisible
            PlaybackUiState.MissingStream -> true
        }

    // The top bar floats over the content instead of docking above it (e.g. in a
    // Scaffold topBar slot), so it never shrinks the video area below it - same
    // overlay treatment as the bottom controls, keeping the video full-size and
    // centered regardless of whether the bar is shown.
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black),
    ) {
        when (val state = uiState) {
            PlaybackUiState.MissingStream -> {
                PlaybackMissingStreamContent(modifier = Modifier.fillMaxSize())
            }

            is PlaybackUiState.Ready -> {
                PlaybackReadyContent(
                    state = state,
                    onToggleControls = viewModel::toggleControls,
                    onSeekChange = viewModel::onSeekChange,
                    onSeekFinished = viewModel::onSeekFinished,
                    onPlay = viewModel::play,
                    onPause = viewModel::pause,
                    onReplay = viewModel::replay,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        if (showTopBar) {
            PlaybackTopBar(
                title = title,
                visible = controlsVisible,
                onBack = {
                    if (uiState is PlaybackUiState.Ready) {
                        viewModel.stop()
                    }
                    onBack()
                },
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaybackTopBar(
    title: String,
    visible: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "topBarAlpha",
    )

    // The scrim bleeds to the true screen edges (matching the bottom controls) and
    // stays constant, while only the bar's own content (title/back button) fades.
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent),
                    ),
                ),
    ) {
        TopAppBar(
            modifier = Modifier.graphicsLayer { this.alpha = alpha },
            title = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, enabled = visible) {
                    Icon(
                        imageVector = AppIcons.ArrowBack,
                        contentDescription = stringResource(Res.string.cd_back),
                    )
                }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                ),
        )
    }
}

@Composable
private fun PlaybackMissingStreamContent(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.no_stream_loaded),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun PlaybackReadyContent(
    state: PlaybackUiState.Ready,
    onToggleControls: () -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Controls float over the video instead of being docked below it, so showing/hiding
    // them (or duration resolving after playback starts) never resizes the video area:
    // the video always gets the full available space and stays centered within it.
    Box(modifier = modifier) {
        PlaybackVideoArea(
            playbackState = state.playbackState,
            onToggleControls = onToggleControls,
            modifier = Modifier.fillMaxSize(),
        )

        // The scrim bleeds to the true screen edges (including under the notch / display
        // cutout in landscape) for a seamless look, while only the interactive content
        // inside is padded clear of the notch and home indicator via windowInsetsPadding.
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                        ),
                    ),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        ).padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                PlaybackProgressControls(
                    visible = state.controlsVisible,
                    progress = state.progress,
                    seekPosition = state.sliderPosition,
                    onSeekChange = onSeekChange,
                    onSeekFinished = onSeekFinished,
                )

                PlaybackTransportControls(
                    visible = state.controlsVisible,
                    playbackState = state.playbackState,
                    onPlay = onPlay,
                    onPause = onPause,
                    onReplay = onReplay,
                )
            }
        }
    }
}
