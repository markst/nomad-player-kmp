package dev.markturnip.nomadplayer.presentation.navigation

import androidx.compose.runtime.Composable

expect class AppCoordinator() {
    fun navigateToVideoDemo()

    fun navigateToPlayback()

    fun navigateToLink()

    fun navigateBack()

    @Composable
    fun Content()
}
