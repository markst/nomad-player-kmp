package dev.markturnip.nomadplayer.presentation.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nomad_player_kmp.shared.generated.resources.Res
import nomad_player_kmp.shared.generated.resources.action_fetch_stream
import nomad_player_kmp.shared.generated.resources.action_play_stream
import nomad_player_kmp.shared.generated.resources.app_name
import nomad_player_kmp.shared.generated.resources.error_with_message
import nomad_player_kmp.shared.generated.resources.stream_url
import nomad_player_kmp.shared.generated.resources.stream_url_placeholder
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    onPlayStream: () -> Unit,
    viewModel: MainViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = viewModel::fetchStream,
                enabled = uiState !is MainUiState.Loading
            ) {
                Text(stringResource(Res.string.action_fetch_stream))
            }

            Spacer(modifier = Modifier.height(24.dp))

            MainStreamStatus(uiState = uiState)

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onPlayStream,
                enabled = uiState is MainUiState.Loaded
            ) {
                Text(stringResource(Res.string.action_play_stream))
            }
        }
    }
}

@Composable
private fun MainStreamStatus(
    uiState: MainUiState,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        MainUiState.Idle -> MainIdleContent(modifier = modifier)
        MainUiState.Loading -> MainLoadingContent(modifier = modifier)
        is MainUiState.Loaded -> MainLoadedContent(state = uiState, modifier = modifier)
        is MainUiState.Error -> MainErrorContent(state = uiState, modifier = modifier)
    }
}

@Composable
private fun MainIdleContent(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.stream_url_placeholder),
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

@Composable
private fun MainLoadingContent(modifier: Modifier = Modifier) {
    CircularProgressIndicator(modifier = modifier)
}

@Composable
private fun MainLoadedContent(
    state: MainUiState.Loaded,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = state.stream.title,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.stream_url, state.stream.url),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MainErrorContent(
    state: MainUiState.Error,
    modifier: Modifier = Modifier
) {
    Text(
        text = stringResource(Res.string.error_with_message, state.message),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}
