package dev.markturnip.nomadplayer.presentation.link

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.markturnip.nomadplayer.presentation.theme.AppIcons
import dev.markturnip.nomadplayer.utils.formatSeconds
import dev.markturnip.streamplayer.PlaybackState
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.action_add_link
import dev.markturnip.nomadplayer.shared.generated.resources.action_clear_queue
import dev.markturnip.nomadplayer.shared.generated.resources.action_paste_link
import dev.markturnip.nomadplayer.shared.generated.resources.cd_back
import dev.markturnip.nomadplayer.shared.generated.resources.cd_next
import dev.markturnip.nomadplayer.shared.generated.resources.cd_pause
import dev.markturnip.nomadplayer.shared.generated.resources.cd_play
import dev.markturnip.nomadplayer.shared.generated.resources.cd_previous
import dev.markturnip.nomadplayer.shared.generated.resources.error_with_message
import dev.markturnip.nomadplayer.shared.generated.resources.link_empty_hint
import dev.markturnip.nomadplayer.shared.generated.resources.link_title
import dev.markturnip.nomadplayer.shared.generated.resources.link_url_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Suppress("DEPRECATION")
@Composable
fun LinkScreen(
    onBack: () -> Unit,
    showBackButton: Boolean = true,
    viewModel: LinkViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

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
                Text(stringResource(Res.string.link_title), style = MaterialTheme.typography.titleLarge)
            }
        },
        bottomBar = {
            if (state.currentIndex != null) {
                LinkTransportBar(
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
            OutlinedTextField(
                value = state.url,
                onValueChange = viewModel::onUrlChange,
                label = { Text(stringResource(Res.string.link_url_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { clipboard.getText()?.text?.let(viewModel::paste) },
                    enabled = !state.loading,
                ) {
                    Text(stringResource(Res.string.action_paste_link))
                }
                Button(onClick = viewModel::add, enabled = !state.loading && state.url.isNotBlank()) {
                    if (state.loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(Res.string.action_add_link))
                    }
                }
                Spacer(Modifier.weight(1f))
                if (state.entries.isNotEmpty()) {
                    TextButton(onClick = viewModel::clear) {
                        Text(stringResource(Res.string.action_clear_queue))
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

            if (state.entries.isEmpty()) {
                Text(
                    text = stringResource(Res.string.link_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 24.dp),
                )
            } else {
                HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(state.entries) { index, entry ->
                        val previousGroup = state.entries.getOrNull(index - 1)?.group
                        if (entry.group != null && entry.group != previousGroup) {
                            Text(
                                text = listOfNotNull(entry.group, entry.artist).joinToString(" · "),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                            )
                        }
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                                    color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (entry.group == null && entry.artist != null) {
                                    Text(entry.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                }
                            }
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
private fun LinkTransportBar(
    state: LinkUiState,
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
