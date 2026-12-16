package dev.markturnip.nomadplayer.presentation.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.markturnip.nomadplayer.domain.StreamInfo
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.nomadplayer.presentation.theme.NomadTheme
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.action_fetch_stream
import dev.markturnip.nomadplayer.shared.generated.resources.action_open_album
import dev.markturnip.nomadplayer.shared.generated.resources.action_play_stream
import dev.markturnip.nomadplayer.shared.generated.resources.app_name
import dev.markturnip.nomadplayer.shared.generated.resources.error_with_message
import dev.markturnip.nomadplayer.shared.generated.resources.stream_url_label
import dev.markturnip.nomadplayer.shared.generated.resources.stream_url_placeholder
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    onPlayStream: () -> Unit,
    onOpenAlbum: () -> Unit,
    viewModel: MainViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = maxHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = viewModel::fetchStream,
                    enabled = uiState !is MainUiState.Loading,
                ) {
                    Text(stringResource(Res.string.action_fetch_stream))
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(onClick = onOpenAlbum) {
                    Text(stringResource(Res.string.action_open_album))
                }

                Spacer(modifier = Modifier.height(24.dp))

                StreamThumbnailCard(
                    uiState = uiState,
                    onPlayStream = onPlayStream,
                    modifier =
                        Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun StreamThumbnailCard(
    uiState: MainUiState,
    onPlayStream: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canPlay = uiState is MainUiState.Loaded
    Surface(
        onClick = onPlayStream,
        enabled = canPlay,
        modifier = modifier.aspectRatio(16f / 9f),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (uiState is MainUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(36.dp))
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Play,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint =
                            if (canPlay) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            },
                    )
                    Text(
                        text = stringResource(Res.string.action_play_stream),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color =
                            if (canPlay) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    MainStreamStatus(uiState = uiState)
                }
            }
        }
    }
}

@Composable
private fun MainStreamStatus(
    uiState: MainUiState,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        MainUiState.Idle -> MainIdleContent(modifier = modifier)
        MainUiState.Loading -> Unit
        is MainUiState.Loaded -> MainLoadedContent(state = uiState, modifier = modifier)
        is MainUiState.Error -> MainErrorContent(state = uiState, modifier = modifier)
    }
}

@Composable
private fun MainIdleContent(modifier: Modifier = Modifier) {
    StreamUrlBlock(
        url = stringResource(Res.string.stream_url_placeholder),
        modifier = modifier,
    )
}

@Composable
private fun MainLoadedContent(
    state: MainUiState.Loaded,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = state.stream.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        StreamUrlBlock(url = state.stream.url)
    }
}

@Composable
private fun StreamUrlBlock(
    url: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.stream_url_label),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = url,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MainErrorContent(
    state: MainUiState.Error,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(Res.string.error_with_message, state.message),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview
@Composable
private fun StreamThumbnailCardIdlePreview() {
    StreamThumbnailCardPreviewHost(uiState = MainUiState.Idle)
}

@Preview
@Composable
private fun StreamThumbnailCardLoadingPreview() {
    StreamThumbnailCardPreviewHost(uiState = MainUiState.Loading)
}

@Preview
@Composable
private fun StreamThumbnailCardLoadedPreview() {
    StreamThumbnailCardPreviewHost(
        uiState =
            MainUiState.Loaded(
                StreamInfo(
                    title = "Nomad Live",
                    url = "https://example.com/live/master.m3u8",
                ),
            ),
    )
}

@Preview
@Composable
private fun StreamThumbnailCardErrorPreview() {
    StreamThumbnailCardPreviewHost(
        uiState = MainUiState.Error("Failed to fetch stream"),
    )
}

@Composable
private fun StreamThumbnailCardPreviewHost(uiState: MainUiState) {
    NomadTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            StreamThumbnailCard(
                uiState = uiState,
                onPlayStream = {},
                modifier = Modifier.width(360.dp),
            )
        }
    }
}
