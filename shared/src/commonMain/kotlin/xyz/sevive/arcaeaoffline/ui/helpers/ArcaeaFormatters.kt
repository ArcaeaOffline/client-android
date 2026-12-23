package xyz.sevive.arcaeaoffline.ui.helpers

import com.ionspin.kotlin.bignum.decimal.RoundingMode
import com.ionspin.kotlin.bignum.decimal.toBigDecimal
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClass
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaScoreGrade
import xyz.sevive.arcaeaoffline.core.database.entities.DifficultyWithSong

/**
 * Rating text split into its rating class display name and level value, for layouts rendering the
 * two separately.
 */
data class RatingTextParts(
    val ratingClass: String,
    val value: String,
)

object ArcaeaFormatters {
    /**
     * Format a score.
     *
     * For example 9_876_543 > "09'876'543"
     */
    fun score(score: Int): String {
        if (score >= 99_999_999) return score.toString()

        val padded = score.toString().padStart(8, '0')
        return "${padded.substring(0, 2)}'${padded.substring(2, 5)}'${padded.substring(5, 8)}"
    }

    /**
     * Formats the given [potential] as a string, truncated toward zero to [scale] decimal places.
     *
     * Uses a fast string-slicing path for standard non-negative decimals (`0.0` up to `1e7`) and
     * falls back to `BigDecimal` for negative values or scientific-notation representations.
     *
     * If [potential] is `null` or non-finite (`NaN` or infinite), returns a dash placeholder
     * matching the target precision (e.g., `"-"` when [scale] is 0, or `"-.---"` when [scale] is 3).
     *
     * @param potential Potential value to format.
     * @param scale Number of decimal places to retain. Must be non-negative.
     * @return Formatted decimal string, or a dash placeholder if [potential] is `null` or non-finite.
     * @throws IllegalArgumentException if [scale] is negative.
     */
    fun potentialToText(
        potential: Double?,
        scale: Int = 3,
    ): String {
        require(scale >= 0) { "scale must be non-negative" }
        if (potential == null || !potential.isFinite()) {
            return if (scale == 0) "-" else "-." + "-".repeat(scale)
        }
        if (potential == 0.0) {
            return if (scale == 0) "0" else "0." + "0".repeat(scale)
        }

        val raw = potential.toString()
        // Fast path: positive numbers without scientific notation (`0.001 <= potential < 1e7`)
        if (potential > 0.0 && 'E' !in raw) {
            val intPart = raw.substringBefore('.')
            val frac = raw.substringAfter('.', "").take(scale).padEnd(scale, '0')
            return if (scale == 0) intPart else "$intPart.$frac"
        }

        // Fallback path: negative values, `< 1e-3` or `>= 1e7`
        val formatted =
            potential
                .toBigDecimal()
                .roundToDigitPositionAfterDecimalPoint(scale.toLong(), RoundingMode.TOWARDS_ZERO)
                .scale(scale.toLong(), RoundingMode.TOWARDS_ZERO)
                .toPlainString()

        // Prevent "-0.000" when a tiny negative value truncates to zero
        val isTruncatedZero = formatted.startsWith("-") && formatted.drop(1).all { it == '0' || it == '.' }
        return if (isTruncatedZero) formatted.drop(1) else formatted
    }

    /**
     * Format the given playResult to a level text.
     *
     * For example, 9900000 > "EX+"
     */
    fun scoreToLevelText(score: Int): String = ArcaeaScoreGrade.of(score).toDisplayString()

    private fun ratingClassDisplayName(
        ratingClassDisplay: ArcaeaRatingClassDisplay,
        short: Boolean,
    ) = if (!short) {
        ratingClassDisplay.toDisplayString()
    } else {
        ratingClassDisplay.toShortDisplayString()
    }

    fun constantTextParts(
        ratingClassDisplay: ArcaeaRatingClassDisplay,
        constant: Int,
        short: Boolean = false,
    ): RatingTextParts {
        val name = ratingClassDisplayName(ratingClassDisplay, short)
        val value = "${constant / 10}.${constant % 10}"

        return RatingTextParts(name, value)
    }

    internal fun ratingTextParts(
        ratingClassDisplay: ArcaeaRatingClassDisplay,
        rating: Int,
        ratingPlus: Boolean,
        short: Boolean = false,
    ): RatingTextParts {
        val name = ratingClassDisplayName(ratingClassDisplay, short)
        val value = if (ratingPlus) "$rating+" else rating.toString()

        return RatingTextParts(name, value)
    }

    internal fun constantTextParts(
        ratingClass: ArcaeaRatingClass,
        constant: Int,
        short: Boolean = false,
    ): RatingTextParts =
        constantTextParts(
            ratingClassDisplay = ArcaeaRatingClassDisplay.of(ratingClass),
            constant = constant,
            short = short,
        )

    internal fun ratingTextParts(
        ratingClass: ArcaeaRatingClass,
        rating: Int,
        ratingPlus: Boolean,
        short: Boolean = false,
    ): RatingTextParts =
        ratingTextParts(
            ratingClassDisplay = ArcaeaRatingClassDisplay.of(ratingClass),
            rating = rating,
            ratingPlus = ratingPlus,
            short = short,
        )

    fun ratingOrConstantTextParts(
        ratingClassDisplay: ArcaeaRatingClassDisplay,
        rating: Int,
        ratingPlus: Boolean,
        constant: Int? = null,
        short: Boolean = false,
    ) = if (constant != null && constant > 0) {
        constantTextParts(
            ratingClassDisplay = ratingClassDisplay,
            constant = constant,
            short = short,
        )
    } else {
        ratingTextParts(
            ratingClassDisplay = ratingClassDisplay,
            rating = rating,
            ratingPlus = ratingPlus,
            short = short,
        )
    }

    fun ratingOrConstantTextParts(
        difficultyWithSong: DifficultyWithSong,
        constant: Int? = null,
        short: Boolean = false,
    ): RatingTextParts =
        ratingOrConstantTextParts(
            ratingClassDisplay = ArcaeaRatingClassDisplay.of(difficultyWithSong.ratingClass, difficultyWithSong.ratingClassAlias),
            rating = difficultyWithSong.rating,
            ratingPlus = difficultyWithSong.ratingPlus,
            constant = constant,
            short = short,
        )
}
