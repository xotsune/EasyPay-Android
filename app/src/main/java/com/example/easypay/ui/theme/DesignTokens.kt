package com.example.easypay.ui.theme

import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Strict 4dp / 8dp Swiss architectural spacing grid.
 */
object EasyPaySpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp

    val screenHorizontal = 20.dp
    val cardPadding = 20.dp
    val sectionGap = 24.dp
    val listItemGap = 10.dp
    val minTouchTarget = 48.dp
    val maxContentWidth = 560.dp
}

/**
 * Crisp Swiss architectural corner radii.
 */
object EasyPayRadius {
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val pill = 999.dp
}

object EasyPayBorder {
    val hairline = 1.dp
    val focus = 1.5.dp
}

val EasyPayShapes = Shapes(
    extraSmall = RoundedCornerShape(EasyPayRadius.xs),
    small = RoundedCornerShape(EasyPayRadius.sm),
    medium = RoundedCornerShape(EasyPayRadius.md),
    large = RoundedCornerShape(EasyPayRadius.lg),
    extraLarge = RoundedCornerShape(EasyPayRadius.xl)
)

object EasyPayMotion {
    const val FastMs = 150
    const val StandardMs = 220
}

@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }
}
