package dev.markturnip.nomadplayer.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SoftBlue = Color(0xFF3B82F6)
private val SoftBlueContainer = Color(0xFFDBEAFE)
private val OnSoftBlueContainer = Color(0xFF1E3A8A)
private val Slate = Color(0xFF64748B)
private val Background = Color(0xFFF8FAFC)
private val OnBackground = Color(0xFF0F172A)
private val ErrorRed = Color(0xFFDC2626)

private val NomadColorScheme =
    lightColorScheme(
        primary = SoftBlue,
        onPrimary = Color.White,
        primaryContainer = SoftBlueContainer,
        onPrimaryContainer = OnSoftBlueContainer,
        secondary = Slate,
        onSecondary = Color.White,
        background = Background,
        onBackground = OnBackground,
        surface = Background,
        onSurface = OnBackground,
        error = ErrorRed,
        onError = Color.White,
    )

@Composable
fun NomadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NomadColorScheme,
        content = content,
    )
}
