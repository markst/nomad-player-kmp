package dev.markturnip.nomadplayer.presentation.album

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.nomadplayer.utils.formatSeconds
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.action_load_album
import dev.markturnip.nomadplayer.shared.generated.resources.album_title
import dev.markturnip.nomadplayer.shared.generated.resources.album_track_count
import dev.markturnip.nomadplayer.shared.generated.resources.album_url_label
import dev.markturnip.nomadplayer.shared.generated.resources.cd_back
import dev.markturnip.nomadplayer.shared.generated.resources.cd_next
import dev.markturnip.nomadplayer.shared.generated.resources.cd_pause
import dev.markturnip.nomadplayer.shared.generated.resources.cd_play
import dev.markturnip.nomadplayer.shared.generated.resources.cd_previous
import dev.markturnip.nomadplayer.shared.generated.resources.error_with_message
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AlbumScreen(
    onBack: () -> Unit,
    showBackButton: Boolean = true,
    viewModel: AlbumViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = {
                            viewModel.stop()
                            onBack()
                        },
                    ) {
                        Icon(AppIcons.ArrowBack, contentDescription = stringResource(Res.string.cd_back))
                    }
                } else {
                    Spacer(Modifier.width(16.dp))
                }
                Text(stringResource(Res.string.album_title), style = MaterialTheme.typography.titleLarge)
            }
        },
        bottomBar = {
            if (state.currentIndex != null) {
                AlbumTransportBar(
                    state = state,
                    onPrevious = viewModel::previous,
                    onNext = viewModel::next,
                    onPlay = viewModel::play,
                    onPause = viewModel::pause,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.url,
                    onValueChange = viewModel::onUrlChange,
                    label = { Text(stringResource(Res.string.album_url_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = viewModel::load, enabled = !state.loading && state.url.isNotBlank()) {
                    if (state.loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(Res.string.action_load_album))
                    }
                }
            }

            state.error?.let {
                Text(
                    text = stringResource(Res.string.error_with_message, it),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            state.album?.let { album ->
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(album.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text =
                            listOfNotNull(album.artist, stringResource(Res.string.album_track_count, album.tracks.size))
                                .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                HorizontalDivider()
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(album.tracks) { index, track ->
                        val current = index == state.currentIndex
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.onTrackClick(index) }
                                    .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TrackMarker(index = index, current = current, playing = state.playbackState == PlaybackState.PLAYING)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                                color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The track number, or a play marker on the current track. */
@Composable
private fun TrackMarker(
    index: Int,
    current: Boolean,
    playing: Boolean,
) {
    Column(modifier = Modifier.width(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (current) {
            Icon(
                imageVector = if (playing) AppIcons.Pause else AppIcons.Play,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text("${index + 1}", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AlbumTransportBar(
    state: AlbumUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        val duration = state.progress.duration
        if (duration > 0) {
            LinearProgressIndicator(
                progress = { (state.progress.elapsed / duration).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "${formatSeconds(state.progress.elapsed)} / ${formatSeconds(duration)}",
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            IconButton(onClick = onPrevious) {
                Icon(AppIcons.SkipPrevious, contentDescription = stringResource(Res.string.cd_previous))
            }
            when (state.playbackState) {
                PlaybackState.PLAYING ->
                    IconButton(onClick = onPause) {
                        Icon(AppIcons.Pause, contentDescription = stringResource(Res.string.cd_pause))
                    }
                PlaybackState.PAUSED ->
                    IconButton(onClick = onPlay) {
                        Icon(AppIcons.Play, contentDescription = stringResource(Res.string.cd_play))
                    }
                else -> IconButton(onClick = {}, enabled = false) { Icon(AppIcons.Play, contentDescription = null) }
            }
            IconButton(onClick = onNext) {
                Icon(AppIcons.SkipNext, contentDescription = stringResource(Res.string.cd_next))
            }
        }
    }
}
