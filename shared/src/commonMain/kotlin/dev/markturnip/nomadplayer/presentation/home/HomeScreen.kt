package dev.markturnip.nomadplayer.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.markturnip.nomadplayer.shared.generated.resources.Res
import dev.markturnip.nomadplayer.shared.generated.resources.app_name
import dev.markturnip.nomadplayer.shared.generated.resources.home_link_player
import dev.markturnip.nomadplayer.shared.generated.resources.home_link_player_description
import dev.markturnip.nomadplayer.shared.generated.resources.home_video_demo
import dev.markturnip.nomadplayer.shared.generated.resources.home_video_demo_description
import org.jetbrains.compose.resources.stringResource

/** Entry point: the video demo and the link player, side by side. */
@Composable
fun HomeScreen(
    onOpenVideoDemo: () -> Unit,
    onOpenLinkPlayer: () -> Unit,
) {
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(modifier = Modifier.height(32.dp))
            HomeCard(
                title = stringResource(Res.string.home_video_demo),
                description = stringResource(Res.string.home_video_demo_description),
                onClick = onOpenVideoDemo,
            )
            Spacer(modifier = Modifier.height(16.dp))
            HomeCard(
                title = stringResource(Res.string.home_link_player),
                description = stringResource(Res.string.home_link_player_description),
                onClick = onOpenLinkPlayer,
            )
        }
    }
}

@Composable
private fun HomeCard(
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
    }
}
