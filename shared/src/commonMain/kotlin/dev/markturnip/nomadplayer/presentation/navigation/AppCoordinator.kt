package dev.markturnip.nomadplayer.presentation.navigation

import androidx.compose.runtime.Composable

expect class AppCoordinator() {
    fun navigateToPlayback()

    fun navigateToAlbum()

    fun navigateBack()

    @Composable
    fun Content()
}
