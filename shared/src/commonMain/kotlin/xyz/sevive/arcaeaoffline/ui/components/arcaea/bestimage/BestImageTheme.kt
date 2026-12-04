package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.VicoTheme
import xyz.sevive.arcaeaoffline.ui.theme.LocalDarkTheme
import xyz.sevive.arcaeaoffline.ui.theme.darkScheme
import xyz.sevive.arcaeaoffline.ui.theme.lightScheme

val LocalBestImagePalette = staticCompositionLocalOf { BestImagePalette.of(BestImageThemeConfig(isDark = false)) }

val BestImagePalette.Companion.current: BestImagePalette
    @Composable @ReadOnlyComposable
    get() = LocalBestImagePalette.current

/**
 * Provides [LocalBestImagePalette] for [config] and patches [MaterialTheme] and [VicoTheme]
 * so downstream text, dividers, and charts follow the palette automatically.
 */
@Composable
fun BestImageTheme(
    config: BestImageThemeConfig,
    content: @Composable () -> Unit,
) {
    // Caching the results for realtime on-screen skeleton previews.
    val palette = remember(config) { BestImagePalette.of(config) }
    val colorScheme =
        remember(palette, config.isDark) {
            palette.toMaterialScheme(if (config.isDark) darkScheme else lightScheme)
        }
    val vicoTheme = remember(palette) { palette.toVicoTheme() }

    CompositionLocalProvider(
        LocalBestImagePalette provides palette,
        LocalDarkTheme provides config.isDark,
    ) {
        ProvideVicoTheme(vicoTheme) {
            MaterialTheme(
                colorScheme = colorScheme,
                content = content,
            )
        }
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

private fun BestImagePalette.toVicoTheme(): VicoTheme =
    VicoTheme(
        // Candlestick charts unused, placeholder only
        candlestickCartesianLayerColors = VicoTheme.CandlestickCartesianLayerColors(text, text, text),
        columnCartesianLayerColors = listOf(text),
        lineCartesianLayerColors = listOf(text),
        lineColor = cardOutline,
        textColor = textDim,
    )
