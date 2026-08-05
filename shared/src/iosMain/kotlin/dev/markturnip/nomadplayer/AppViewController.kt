package dev.markturnip.nomadplayer

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

@Suppress("unused", "FunctionName") // Called from Swift (SceneDelegate); PascalCase matches UIKit naming
fun AppViewController(): UIViewController = ComposeUIViewController { App() }


