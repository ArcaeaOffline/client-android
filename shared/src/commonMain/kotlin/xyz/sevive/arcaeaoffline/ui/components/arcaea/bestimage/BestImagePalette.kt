package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.blend.Blend
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.dynamiccolor.Variant
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeCmf
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultClearType
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.ui.components.RatingClassAccent
import xyz.sevive.arcaeaoffline.ui.theme.ArcaeaColors

/**
 * The user-selectable theme of a best image render.
 *
 * @param isDark Light or dark render mode.
 * @param seed Seed color of the Material dynamic scheme built by [BestImagePalette.of].
 * @param variant Material dynamic color variant the scheme palettes are derived with.
 * @param specVersion Material color spec revision. Variants without 2025 support render with
 *   [ColorSpec.SpecVersion.SPEC_2021] regardless of this value, and [Variant.CMF] always renders
 *   with [ColorSpec.SpecVersion.SPEC_2026]. See [Variant.supports].
 */
@Immutable
data class BestImageThemeConfig(
    val isDark: Boolean = false,
    val seed: Color = Color(DEFAULT_SEED_ARGB),
    val variant: Variant = Variant.VIBRANT,
    val specVersion: ColorSpec.SpecVersion = ColorSpec.SpecVersion.SPEC_2025,
) {
    companion object {
        const val DEFAULT_SEED_ARGB = 0xFF6750A4L

        val DEFAULT = BestImageThemeConfig()
    }
}

@Immutable
data class ClearTypeBadgeStyle(
    val fillBrush: Brush,
    /** Border gradient, with mode-adjusted alpha. */
    val borderBrush: Brush,
    val textColor: Color,
)

/** The resolved color set of a best image render. See [of] for the derivation. */
@Immutable
data class BestImagePalette(
    /** Whole-image background color. */
    val background: Color,
    val cardBackground: Color,
    val cardOutline: Color,
    val text: Color,
    /** Secondary text. */
    val textDim: Color,
    val watermark: Color,
    val pure: Color,
    val far: Color,
    val lost: Color,
    val ratingAccents: Map<ArcaeaRatingClassDisplay, RatingClassAccent>,
    val clearTypeBadges: Map<ArcaeaPlayResultClearType?, ClearTypeBadgeStyle>,
) {
    companion object {
        /** Resolves every color from [config]. */
        fun of(config: BestImageThemeConfig): BestImagePalette {
            val seedHct = Hct.fromInt(config.seed.toArgb())
            val scheme = schemeOf(config, seedHct)
            val onBackground = Color(scheme.onSurface)
            val arcaea = if (config.isDark) ArcaeaColors.Dark else ArcaeaColors.Light

            return BestImagePalette(
                background = Color(scheme.surfaceContainer),
                cardBackground = Color(scheme.surfaceContainerLow),
                cardOutline = Color(scheme.outlineVariant).copy(alpha = CARD_OUTLINE_ALPHA),
                text = onBackground,
                textDim = Color(scheme.onSurfaceVariant).copy(alpha = TEXT_DIM_ALPHA),
                watermark = onBackground.copy(alpha = WATERMARK_ALPHA),
                pure = arcaea.pure,
                far = arcaea.far,
                lost = arcaea.lost,
                ratingAccents =
                    ArcaeaRatingClassDisplay.entries.associateWith { ratingClassAccent(it, config, seedHct) },
                clearTypeBadges = clearTypeBadgeStyles(config),
            )
        }

        private fun schemeOf(
            config: BestImageThemeConfig,
            seedHct: Hct,
        ): DynamicScheme {
            val specVersion = config.specVersion
            return when (config.variant) {
                Variant.MONOCHROME -> SchemeMonochrome(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.NEUTRAL -> SchemeNeutral(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.TONAL_SPOT -> SchemeTonalSpot(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.VIBRANT -> SchemeVibrant(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.EXPRESSIVE -> SchemeExpressive(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.FIDELITY -> SchemeFidelity(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.CONTENT -> SchemeContent(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.RAINBOW -> SchemeRainbow(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                Variant.FRUIT_SALAD -> SchemeFruitSalad(seedHct, config.isDark, CONTRAST_LEVEL, specVersion)

                // CMF does not have internal spec fallback mechanisms, any version except 2026 will raise an IllegalArgumentException
                Variant.CMF -> SchemeCmf(seedHct, config.isDark, CONTRAST_LEVEL, ColorSpec.SpecVersion.SPEC_2026)
            }
        }

        private fun ratingClassAccent(
            display: ArcaeaRatingClassDisplay,
            config: BestImageThemeConfig,
            seedHct: Hct,
        ): RatingClassAccent {
            val arcaea = if (config.isDark) ArcaeaColors.Dark else ArcaeaColors.Light
            val source =
                when (display) {
                    ArcaeaRatingClassDisplay.PAST -> arcaea.past
                    ArcaeaRatingClassDisplay.PRESENT -> arcaea.present
                    ArcaeaRatingClassDisplay.FUTURE -> arcaea.future
                    ArcaeaRatingClassDisplay.BEYOND -> arcaea.beyond
                    ArcaeaRatingClassDisplay.ETERNAL -> arcaea.eternal
                    ArcaeaRatingClassDisplay.INSCRIBED -> arcaea.inscribed
                }

            // Harmonize the class color toward the seed hue so strongly-tinted seeds do not fight
            // the accent.
            val hct = Blend.harmonize(Hct.fromInt(source.toArgb()), seedHct)
            val accentColor = Color(hct.toInt())
            val textColor = Color(hct.withTone(if (config.isDark) 80.0 else 32.0).toInt())
            val brush =
                if (config.isDark) {
                    val backgroundEnd = Color(hct.withTone(20.0).toInt())
                    Brush.horizontalGradient(
                        0.48f to backgroundEnd.copy(alpha = 0f),
                        0.68f to backgroundEnd.copy(alpha = 0.12f),
                        0.84f to backgroundEnd.copy(alpha = 0.45f),
                        0.94f to backgroundEnd.copy(alpha = 0.78f),
                        1.00f to backgroundEnd.copy(alpha = 0.90f),
                    )
                } else {
                    Brush.horizontalGradient(
                        0.00f to accentColor.copy(alpha = 0f),
                        0.40f to accentColor.copy(alpha = 0f),
                        1.00f to accentColor.copy(alpha = 0.22f),
                    )
                }

            return RatingClassAccent(brush, textColor)
        }

        private fun clearTypeBadgeStyles(config: BestImageThemeConfig): Map<ArcaeaPlayResultClearType?, ClearTypeBadgeStyle> =
            buildMap {
                ArcaeaPlayResultClearType.entries.forEach {
                    put(it, clearTypeBadgeStyle(ClearTypeBadgeColors.of(it), config.isDark))
                }
                put(null, clearTypeBadgeStyle(ClearTypeBadgeColors.UNKNOWN, config.isDark))
            }

        private fun clearTypeBadgeStyle(
            colors: ClearTypeBadgeColors,
            isDark: Boolean,
        ): ClearTypeBadgeStyle {
            val textColor =
                if (colors.shouldHighlight) {
                    Color(Hct.fromInt(colors.base.toArgb()).withTone(95.0).toInt())
                } else {
                    Color(
                        Hct
                            .fromInt(colors.base.toArgb())
                            .withChroma(if (isDark) 120.0 else 40.0)
                            .withTone(if (isDark) 65.0 else 40.0)
                            .toInt(),
                    )
                }
            // The gradients are game-identity colors and intentionally stay unchanged. Only
            // the alphas adapt to the mode.
            val fillAlpha =
                when {
                    colors.shouldHighlight -> 1f
                    else -> 0.14f
                }
            val borderAlpha = if (colors.shouldHighlight || !isDark) 1f else 0.6f

            return ClearTypeBadgeStyle(
                fillBrush = Brush.verticalGradient(colors.gradient.map { it.copy(alpha = it.alpha * fillAlpha) }),
                borderBrush = Brush.verticalGradient(colors.gradient.map { it.copy(alpha = it.alpha * borderAlpha) }),
                textColor = textColor,
            )
        }
    }
}

private const val TEXT_DIM_ALPHA = 0.7f
private const val CARD_OUTLINE_ALPHA = 0.6f
private const val WATERMARK_ALPHA = 0.08f

private const val CONTRAST_LEVEL = 0.0

/** Spec revisions a scheme of [this] variant is defined in. */
val Variant.supportedSpecVersions: Set<ColorSpec.SpecVersion>
    get() =
        when (this) {
            Variant.EXPRESSIVE, Variant.VIBRANT, Variant.TONAL_SPOT, Variant.NEUTRAL -> {
                setOf(ColorSpec.SpecVersion.SPEC_2021, ColorSpec.SpecVersion.SPEC_2025)
            }

            Variant.MONOCHROME, Variant.FIDELITY, Variant.CONTENT, Variant.RAINBOW, Variant.FRUIT_SALAD -> {
                setOf(ColorSpec.SpecVersion.SPEC_2021)
            }

            Variant.CMF -> {
                setOf(ColorSpec.SpecVersion.SPEC_2026)
            }
        }

/** Whether [this] variant is defined in [spec]. */
fun Variant.supports(spec: ColorSpec.SpecVersion): Boolean = spec in supportedSpecVersions

/** Static game-identity colors of each clear type. */
internal enum class ClearTypeBadgeColors(
    val base: Color,
    val gradient: List<Color>,
    val shouldHighlight: Boolean = false,
) {
    TRACK_LOST(
        Color(0xFFA73E5E),
        listOf(Color(0xFF722740), Color(0xFFB44566)),
    ),
    NORMAL_CLEAR(
        Color(0xFF623263),
        listOf(Color(0xFF54275A), Color(0xFF804D7A)),
    ),
    EASY_CLEAR(
        Color(0xFF29707B),
        listOf(Color(0xFF16464C), Color(0xFF286E78)),
    ),
    HARD_CLEAR(
        Color(0xFF7D0B31),
        listOf(Color(0xFF7D0B31), Color(0xFFBD6283)),
    ),
    FULL_RECALL(
        Color(0xFF772A7A),
        listOf(Color(0xFF52274D), Color(0xFF772979)),
        shouldHighlight = true,
    ),
    PURE_MEMORY(
        Color(0xFF257D9B),
        listOf(Color(0xFF257D9B), Color(0xFF524C8C)),
        shouldHighlight = true,
    ),
    UNKNOWN(
        Color(0xFF9E9E9E),
        listOf(Color(0xFF9E9E9E), Color(0xFF9E9E9E)),
    ),
    ;

    companion object {
        fun of(clearType: ArcaeaPlayResultClearType?): ClearTypeBadgeColors =
            when (clearType) {
                ArcaeaPlayResultClearType.TRACK_LOST -> TRACK_LOST
                ArcaeaPlayResultClearType.NORMAL_CLEAR -> NORMAL_CLEAR
                ArcaeaPlayResultClearType.EASY_CLEAR -> EASY_CLEAR
                ArcaeaPlayResultClearType.HARD_CLEAR -> HARD_CLEAR
                ArcaeaPlayResultClearType.FULL_RECALL -> FULL_RECALL
                ArcaeaPlayResultClearType.PURE_MEMORY -> PURE_MEMORY
                null -> UNKNOWN
            }
    }
}
