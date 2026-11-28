package com.example.easypay.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.easypay.utils.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = SwissLightPrimary,
    onPrimary = SwissLightOnPrimary,
    primaryContainer = SwissLightPrimaryContainer,
    onPrimaryContainer = SwissLightOnPrimaryContainer,
    secondary = SwissLightSecondary,
    onSecondary = SwissLightOnSecondary,
    secondaryContainer = SwissLightSecondaryContainer,
    onSecondaryContainer = SwissLightOnSecondaryContainer,
    tertiary = SwissLightPrimary,
    onTertiary = SwissLightOnPrimary,
    background = SwissLightBackground,
    onBackground = SwissLightOnBackground,
    surface = SwissLightSurface,
    onSurface = SwissLightOnSurface,
    surfaceVariant = SwissLightSurfaceLow,
    onSurfaceVariant = SwissLightOnSurfaceMuted,
    surfaceContainerLowest = SwissLightSurface,
    surfaceContainerLow = SwissLightSurfaceLow,
    surfaceContainer = SwissLightSurfaceContainer,
    surfaceContainerHigh = SwissLightSurfaceHigh,
    surfaceContainerHighest = SwissLightSurfaceHigh,
    outline = SwissLightOutline,
    outlineVariant = SwissLightOutlineVariant,
    error = SwissLightError,
    onError = SwissLightOnError,
    errorContainer = SwissLightErrorContainer,
    onErrorContainer = SwissLightOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = SwissDarkPrimary,
    onPrimary = SwissDarkOnPrimary,
    primaryContainer = SwissDarkPrimaryContainer,
    onPrimaryContainer = SwissDarkOnPrimaryContainer,
    secondary = SwissDarkSecondary,
    onSecondary = SwissDarkOnSecondary,
    secondaryContainer = SwissDarkSecondaryContainer,
    onSecondaryContainer = SwissDarkOnSecondaryContainer,
    tertiary = SwissDarkPrimary,
    onTertiary = SwissDarkOnPrimary,
    background = SwissDarkBackground,
    onBackground = SwissDarkOnBackground,
    surface = SwissDarkSurface,
    onSurface = SwissDarkOnSurface,
    surfaceVariant = SwissDarkSurfaceLow,
    onSurfaceVariant = SwissDarkOnSurfaceMuted,
    surfaceContainerLowest = SwissDarkBackground,
    surfaceContainerLow = SwissDarkSurface,
    surfaceContainer = SwissDarkSurfaceLow,
    surfaceContainerHigh = SwissDarkSurfaceContainer,
    surfaceContainerHighest = SwissDarkSurfaceHigh,
    outline = SwissDarkOutline,
    outlineVariant = SwissDarkOutlineVariant,
    error = SwissDarkError,
    onError = SwissDarkOnError,
    errorContainer = SwissDarkErrorContainer,
    onErrorContainer = SwissDarkOnErrorContainer
)

object EasyPayThemeTokens {
    val colors: EasyPayExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalEasyPayColors.current
}

@Composable
fun EasyPayTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (useDarkTheme) DarkEasyPayExtendedColors else LightEasyPayExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDarkTheme
                controller.isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(LocalEasyPayColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = EasyPayShapes,
            content = content
        )
    }
}
