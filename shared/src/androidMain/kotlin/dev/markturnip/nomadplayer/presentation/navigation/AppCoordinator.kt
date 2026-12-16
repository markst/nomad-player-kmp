package dev.markturnip.nomadplayer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.markturnip.nomadplayer.presentation.home.HomeScreen
import dev.markturnip.nomadplayer.presentation.link.LinkScreen
import dev.markturnip.nomadplayer.presentation.main.VideoDemoScreen
import dev.markturnip.nomadplayer.presentation.playback.PlaybackScreen

actual class AppCoordinator actual constructor() {
    private var navController: NavHostController? by mutableStateOf(null)

    @Composable
    actual fun Content() {
        val controller = rememberNavController()
        navController = controller

        NavHost(navController = controller, startDestination = HomeRoute) {
            composable<HomeRoute> {
                HomeScreen(onOpenVideoDemo = ::navigateToVideoDemo, onOpenLinkPlayer = ::navigateToLink)
            }
            composable<VideoDemoRoute> {
                VideoDemoScreen(onPlayStream = ::navigateToPlayback)
            }
            composable<PlaybackRoute> {
                PlaybackScreen(onBack = ::navigateBack)
            }
            composable<LinkRoute> {
                LinkScreen(onBack = ::navigateBack)
            }
        }
    }

    actual fun navigateToVideoDemo() {
        navController?.navigate(VideoDemoRoute)
    }

    actual fun navigateToPlayback() {
        navController?.navigate(PlaybackRoute)
    }

    actual fun navigateToLink() {
        navController?.navigate(LinkRoute)
    }

    actual fun navigateBack() {
        navController?.popBackStack()
    }
}
