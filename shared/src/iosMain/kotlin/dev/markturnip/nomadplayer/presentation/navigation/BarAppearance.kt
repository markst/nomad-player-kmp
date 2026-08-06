package dev.markturnip.nomadplayer.presentation.navigation

import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIColor
import platform.UIKit.UINavigationBar
import platform.UIKit.UINavigationBarAppearance

@OptIn(ExperimentalForeignApi::class)
fun applyBarAppearance(navigationBar: UINavigationBar) {
    val appearance =
        UINavigationBarAppearance().apply {
            configureWithTransparentBackground()
            backgroundEffect = null
            shadowColor = UIColor.clearColor
        }
    navigationBar.translucent = true
    navigationBar.barTintColor = null
    navigationBar.backgroundColor = UIColor.clearColor
    navigationBar.standardAppearance = appearance
    navigationBar.compactAppearance = appearance
    navigationBar.scrollEdgeAppearance = appearance
}
