package dev.markturnip.nomadplayer.presentation.playback

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.streamplayer.PlatformMediaPlayer
import nomad_player_kmp.shared.generated.resources.Res
import nomad_player_kmp.shared.generated.resources.cd_back
import nomad_player_kmp.shared.generated.resources.no_stream_loaded
import nomad_player_kmp.shared.generated.resources.playback_title_fallback
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackScreen(
    onBack: () -> Unit,
    showTopBar: Boolean = true,
    viewModel: PlaybackViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val title = when (val state = uiState) {
        is PlaybackUiState.Ready -> state.title
        PlaybackUiState.MissingStream -> stringResource(Res.string.playback_title_fallback)
    }
    val controlsVisible = when (val state = uiState) {
        is PlaybackUiState.Ready -> state.controlsVisible
        PlaybackUiState.MissingStream -> true
    }

    Scaffold(
        containerColor = Color.Black,
        contentColor = Color.White,
        contentWindowInsets = if (showTopBar) {
            WindowInsets.safeDrawing
        } else {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        },
        topBar = {
            if (showTopBar) {
                PlaybackTopBar(
                    title = title,
                    visible = controlsVisible,
                    onBack = {
                        if (uiState is PlaybackUiState.Ready) {
                            viewModel.stop()
                        }
                        onBack()
                    }
                )
            }
        }
    ) { innerPadding ->
        when (val state = uiState) {
            PlaybackUiState.MissingStream -> {
                PlaybackMissingStreamContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            is PlaybackUiState.Ready -> {
                PlaybackReadyContent(
                    state = state,
                    player = viewModel.player,
                    onToggleControls = viewModel::toggleControls,
                    onSeekChange = viewModel::onSeekChange,
                    onSeekFinished = viewModel::onSeekFinished,
                    onPlay = viewModel::play,
                    onPause = viewModel::pause,
                    onReplay = viewModel::replay,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaybackTopBar(
    title: String,
    visible: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "topBarAlpha"
    )

    TopAppBar(
        modifier = modifier.graphicsLayer { this.alpha = alpha },
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack, enabled = visible) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = stringResource(Res.string.cd_back)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Black,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}

@Composable
private fun PlaybackMissingStreamContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Res.string.no_stream_loaded),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun PlaybackReadyContent(
    state: PlaybackUiState.Ready,
    player: PlatformMediaPlayer,
    onToggleControls: () -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        PlaybackVideoArea(
            player = player,
            playbackState = state.playbackState,
            onToggleControls = onToggleControls,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            PlaybackProgressControls(
                visible = state.controlsVisible,
                progress = state.progress,
                seekPosition = state.sliderPosition,
                onSeekChange = onSeekChange,
                onSeekFinished = onSeekFinished
            )

            PlaybackTransportControls(
                playbackState = state.playbackState,
                onPlay = onPlay,
                onPause = onPause,
                onReplay = onReplay
            )
        }
    }
}
