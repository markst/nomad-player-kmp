@file:OptIn(ExperimentalForeignApi::class)

package dev.markturnip.nomadplayer.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitViewController
import androidx.compose.ui.window.ComposeUIViewController
import dev.markturnip.nomadplayer.presentation.home.HomeScreen
import dev.markturnip.nomadplayer.presentation.link.LinkScreen
import dev.markturnip.nomadplayer.presentation.main.VideoDemoScreen
import dev.markturnip.nomadplayer.presentation.playback.PlaybackScreen
import dev.markturnip.nomadplayer.presentation.theme.NomadTheme
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UINavigationController
import platform.UIKit.UIRectEdgeNone

actual class AppCoordinator(
    private val navigationController: UINavigationController,
) {
    actual constructor() : this(UINavigationController()) {
        setupNavigationController()
    }

    private fun setupNavigationController() {
        val mainVC =
            ComposeUIViewController {
                NomadTheme {
                    HomeScreen(onOpenVideoDemo = ::navigateToVideoDemo, onOpenLinkPlayer = ::navigateToLink)
                }
            }
        navigationController.setViewControllers(listOf(mainVC), animated = false)
        applyBarAppearance(navigationController.navigationBar)
        disableFullContentSwipeBack()
    }

    // iOS 26 added `interactiveContentPopGestureRecognizer`, which lets a horizontal
    // swipe starting anywhere in the content area (not just the screen edge) pop the
    // navigation stack. That conflicts with in-app horizontal drags (e.g. the seek
    // slider), so keep only the classic edge-swipe pop gesture. Null on older OS
    // versions where the property is unavailable.
    private fun disableFullContentSwipeBack() {
        navigationController.interactiveContentPopGestureRecognizer?.enabled = false
    }

    @Composable
    actual fun Content() {
        UIKitViewController(
            factory = { navigationController },
            modifier = Modifier.fillMaxSize(),
        )
    }

    actual fun navigateToVideoDemo() {
        val demoVC =
            ComposeUIViewController {
                NomadTheme {
                    VideoDemoScreen(onPlayStream = ::navigateToPlayback)
                }
            }
        // Same as the link screen: keep the content below the transparent navigation bar.
        demoVC.edgesForExtendedLayout = UIRectEdgeNone
        navigationController.pushViewController(demoVC, animated = true)
    }

    actual fun navigateToPlayback() {
        val playbackVC =
            ComposeUIViewController {
                NomadTheme {
                    PlaybackScreen(
                        onBack = ::navigateBack,
                        showTopBar = false,
                    )
                }
            }
        navigationController.pushViewController(playbackVC, animated = true)
    }

    actual fun navigateToLink() {
        val albumVC =
            ComposeUIViewController {
                NomadTheme {
                    // The navigation controller provides the back button.
                    LinkScreen(onBack = ::navigateBack, showBackButton = false)
                }
            }
        // The transparent navigation bar swallows touches over the top of the content, and this screen has
        // controls there, so lay the content out below the bar.
        albumVC.edgesForExtendedLayout = UIRectEdgeNone
        navigationController.pushViewController(albumVC, animated = true)
    }

    actual fun navigateBack() {
        navigationController.popViewControllerAnimated(animated = true)
    }
}
