package com.example.easypay.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Consistent Swiss geometric outline vector icons (1.75dp stroke on 24dp viewport)
 * to keep icon styling crisp and uniform without adding extra icon pack dependencies.
 */
object EasyPayIcons {

    private fun swissStrokeIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.85f,
        pathBuilder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            fillAlpha = 1f,
            stroke = SolidColor(Color.Black),
            strokeAlpha = 1f,
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            strokeLineMiter = 4f,
            pathFillType = PathFillType.NonZero,
            pathBuilder = pathBuilder
        )
    }

    val ArrowUpRight: ImageVector by lazy {
        swissStrokeIcon("ArrowUpRight") {
            strokePath {
                moveTo(7f, 17f)
                lineTo(17f, 7f)
                moveTo(9f, 7f)
                horizontalLineTo(17f)
                verticalLineTo(15f)
            }
        }
    }

    val ArrowDownLeft: ImageVector by lazy {
        swissStrokeIcon("ArrowDownLeft") {
            strokePath {
                moveTo(17f, 7f)
                lineTo(7f, 17f)
                moveTo(15f, 17f)
                horizontalLineTo(7f)
                verticalLineTo(9f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        swissStrokeIcon("Copy") {
            strokePath {
                moveTo(9f, 9f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 11f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                horizontalLineTo(11f)
                arcTo(2f, 2f, 0f, false, true, 9f, 19f)
                verticalLineTo(9f)
                close()
                moveTo(5f, 15f)
                horizontalLineTo(4f)
                arcTo(2f, 2f, 0f, false, true, 2f, 13f)
                verticalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 4f, 3f)
                horizontalLineTo(12f)
                arcTo(2f, 2f, 0f, false, true, 14f, 5f)
                verticalLineTo(6f)
            }
        }
    }

    val Visibility: ImageVector by lazy {
        swissStrokeIcon("Visibility") {
            strokePath {
                moveTo(2f, 12f)
                curveTo(4.5f, 7.5f, 8f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(19.5f, 16.5f, 16f, 18.5f, 12f, 18.5f)
                curveTo(8f, 18.5f, 4.5f, 16.5f, 2f, 12f)
                close()
                moveTo(12f, 9f)
                arcTo(3f, 3f, 0f, true, true, 11.99f, 9f)
                close()
            }
        }
    }

    val VisibilityOff: ImageVector by lazy {
        swissStrokeIcon("VisibilityOff") {
            strokePath {
                moveTo(3f, 3f)
                lineTo(21f, 21f)
                moveTo(10.6f, 10.6f)
                arcTo(2.5f, 2.5f, 0f, false, false, 13.4f, 13.4f)
                moveTo(9.4f, 5.8f)
                curveTo(10.2f, 5.6f, 11.1f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(21.1f, 13.6f, 20f, 14.9f, 18.7f, 15.9f)
                moveTo(14.8f, 18.1f)
                curveTo(13.9f, 18.4f, 13f, 18.5f, 12f, 18.5f)
                curveTo(8f, 18.5f, 4.5f, 16.5f, 2f, 12f)
                curveTo(3.2f, 9.8f, 4.7f, 8.2f, 6.4f, 7.1f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        swissStrokeIcon("ShieldCheck") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(19f, 6f)
                verticalLineTo(11.5f)
                curveTo(19f, 16.2f, 16f, 19.8f, 12f, 21f)
                curveTo(8f, 19.8f, 5f, 16.2f, 5f, 11.5f)
                verticalLineTo(6f)
                lineTo(12f, 3f)
                close()
                moveTo(9f, 12.2f)
                lineTo(11f, 14.2f)
                lineTo(15.5f, 9.7f)
            }
        }
    }

    val Receipt: ImageVector by lazy {
        swissStrokeIcon("Receipt") {
            strokePath {
                moveTo(5f, 3f)
                horizontalLineTo(19f)
                verticalLineTo(21f)
                lineTo(16.5f, 19.2f)
                lineTo(14f, 21f)
                lineTo(12f, 19.2f)
                lineTo(10f, 21f)
                lineTo(7.5f, 19.2f)
                lineTo(5f, 21f)
                verticalLineTo(3f)
                close()
                moveTo(8.5f, 8f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 12f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 16f)
                horizontalLineTo(12.5f)
            }
        }
    }

    val People: ImageVector by lazy {
        swissStrokeIcon("People") {
            strokePath {
                moveTo(9f, 11f)
                arcTo(3.5f, 3.5f, 0f, true, true, 8.99f, 11f)
                close()
                moveTo(3f, 20f)
                curveTo(3f, 16.8f, 5.7f, 15f, 9f, 15f)
                curveTo(12.3f, 15f, 15f, 16.8f, 15f, 20f)
                moveTo(16.5f, 11f)
                arcTo(2.5f, 2.5f, 0f, true, true, 16.49f, 11f)
                moveTo(16.5f, 15.2f)
                curveTo(19f, 15.4f, 21f, 17f, 21f, 20f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        swissStrokeIcon("Sun") {
            strokePath {
                moveTo(12f, 8f)
                arcTo(4f, 4f, 0f, true, true, 11.99f, 8f)
                close()
                moveTo(12f, 2.5f)
                verticalLineTo(4.5f)
                moveTo(12f, 19.5f)
                verticalLineTo(21.5f)
                moveTo(4.5f, 12f)
                horizontalLineTo(2.5f)
                moveTo(21.5f, 12f)
                horizontalLineTo(19.5f)
                moveTo(5.8f, 5.8f)
                lineTo(7.2f, 7.2f)
                moveTo(16.8f, 16.8f)
                lineTo(18.2f, 18.2f)
                moveTo(18.2f, 5.8f)
                lineTo(16.8f, 7.2f)
                moveTo(7.2f, 16.8f)
                lineTo(5.8f, 18.2f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        swissStrokeIcon("Moon") {
            strokePath {
                moveTo(20f, 14.5f)
                arcTo(7.5f, 7.5f, 0f, true, true, 9.5f, 4f)
                arcTo(6f, 6f, 0f, false, false, 20f, 14.5f)
                close()
            }
        }
    }

    val SystemTheme: ImageVector by lazy {
        swissStrokeIcon("SystemTheme") {
            strokePath {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
                close()
                moveTo(12f, 3f)
                verticalLineTo(21f)
            }
        }
    }
}
