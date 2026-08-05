package dev.markturnip.nomadplayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.markturnip.nomadplayer.presentation.navigation.AppCoordinator
import dev.markturnip.nomadplayer.presentation.theme.NomadTheme

@Composable
fun App() {
    NomadTheme {
        val coordinator = remember { AppCoordinator() }
        coordinator.Content()
    }
}
