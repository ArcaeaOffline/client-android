package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import xyz.sevive.arcaeaoffline.ui.theme.LocalDarkTheme
import xyz.sevive.arcaeaoffline.ui.theme.darkScheme
import xyz.sevive.arcaeaoffline.ui.theme.lightScheme

val LocalBestImagePalette = staticCompositionLocalOf { BestImagePalette.of(BestImageThemeConfig(isDark = false)) }

val BestImagePalette.Companion.current: BestImagePalette
    @Composable @ReadOnlyComposable
    get() = LocalBestImagePalette.current

/**
 * Provides [LocalBestImagePalette] for [config] and patches [MaterialTheme]
 * so downstream Material text and dividers follow the palette automatically.
 */
@Composable
fun BestImageTheme(
    config: BestImageThemeConfig,
    content: @Composable () -> Unit,
) {
    val palette = remember(config) { BestImagePalette.of(config) }

    CompositionLocalProvider(
        LocalBestImagePalette provides palette,
        LocalDarkTheme provides config.isDark,
    ) {
        MaterialTheme(
            colorScheme = palette.toMaterialScheme(if (config.isDark) darkScheme else lightScheme),
            content = content,
        )
    }
}

private fun BestImagePalette.toMaterialScheme(base: ColorScheme): ColorScheme =
    base.copy(
        background = background,
        surface = cardBackground,
        surfaceVariant = cardBackground,
        surfaceContainerLowest = background,
        surfaceContainerLow = background,
        surfaceContainer = background,
        surfaceContainerHigh = cardBackground,
        surfaceContainerHighest = cardBackground,
        onBackground = text,
        onSurface = text,
        onSurfaceVariant = textDim,
        // cardOutline bakes in alpha for card borders, while Material dividers expect an opaque color.
        outlineVariant = cardOutline.copy(alpha = 1f),
    )
