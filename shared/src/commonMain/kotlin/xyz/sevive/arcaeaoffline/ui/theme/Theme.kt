package xyz.sevive.arcaeaoffline.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalExtendedColorScheme = staticCompositionLocalOf { ExtendedColorScheme() }

/**
 * The dark mode resolved by the nearest enclosing theme scope, or `null` when no scope provides
 * one.
 *
 * [xyz.sevive.arcaeaoffline.ui.theme.isSystemInDarkTheme] can be used as a fallback.
 */
val LocalDarkTheme = staticCompositionLocalOf<Boolean?> { null }

@Composable
expect fun isSystemInDarkTheme(): Boolean

@Composable
expect fun ArcaeaOfflineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
)
