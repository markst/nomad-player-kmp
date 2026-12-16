package dev.markturnip.nomadplayer.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline [ImageVector]s used across the app.
 *
 * Deliberately avoids the Material Icons artifact (`material-icons-*`) so we
 * keep the dependency graph small and fully control glyph shape / tint.
 */
object AppIcons {
    val Play: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Play",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(8f, 5f)
                    verticalLineToRelative(14f)
                    lineToRelative(11f, -7f)
                    close()
                }
            }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Pause",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6f, 5f)
                    horizontalLineToRelative(4f)
                    verticalLineToRelative(14f)
                    horizontalLineTo(6f)
                    close()
                    moveTo(14f, 5f)
                    horizontalLineToRelative(4f)
                    verticalLineToRelative(14f)
                    horizontalLineToRelative(-4f)
                    close()
                }
            }.build()
    }

    val Replay: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Replay",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 5f)
                    verticalLineTo(1f)
                    lineTo(7f, 6f)
                    lineToRelative(5f, 5f)
                    verticalLineTo(7f)
                    curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
                    reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
                    reflectiveCurveToRelative(-6f, -2.69f, -6f, -6f)
                    horizontalLineTo(4f)
                    curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
                    reflectiveCurveToRelative(8f, -3.58f, 8f, -8f)
                    reflectiveCurveToRelative(-3.58f, -8f, -8f, -8f)
                    close()
                }
            }.build()
    }

    val ArrowBack: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "ArrowBack",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20f, 11f)
                    horizontalLineTo(7.83f)
                    lineToRelative(5.59f, -5.59f)
                    lineTo(12f, 4f)
                    lineToRelative(-8f, 8f)
                    lineToRelative(8f, 8f)
                    lineToRelative(1.41f, -1.41f)
                    lineTo(7.83f, 13f)
                    horizontalLineTo(20f)
                    verticalLineToRelative(-2f)
                    close()
                }
            }.build()
    }

    val SkipNext: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "SkipNext",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6f, 18f)
                    lineToRelative(8.5f, -6f)
                    lineTo(6f, 6f)
                    verticalLineToRelative(12f)
                    close()
                    moveTo(16f, 6f)
                    verticalLineToRelative(12f)
                    horizontalLineToRelative(2f)
                    verticalLineTo(6f)
                    horizontalLineToRelative(-2f)
                    close()
                }
            }.build()
    }

    val SkipPrevious: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "SkipPrevious",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6f, 6f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(12f)
                    horizontalLineTo(6f)
                    close()
                    moveTo(9.5f, 12f)
                    lineToRelative(8.5f, 6f)
                    verticalLineTo(6f)
                    close()
                }
            }.build()
    }
}
