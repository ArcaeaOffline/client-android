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
     * Format the given potential to text, truncated (towards zero) to [scale] decimal places.
     * If the potential is null, return a placeholder of the same width.
     */
    fun potentialToText(
        potential: Double?,
        scale: Int = 3,
    ): String =
        potential
            ?.toBigDecimal()
            ?.roundToDigitPositionAfterDecimalPoint(scale.toLong(), RoundingMode.TOWARDS_ZERO)
            ?.scale(scale.toLong())
            ?.toPlainString() ?: ("-." + "-".repeat(scale))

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

    internal fun constantTextParts(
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
        difficultyWithSong: DifficultyWithSong,
        constant: Int = 0,
        short: Boolean = false,
    ): RatingTextParts {
        val ratingClassDisplay = ArcaeaRatingClassDisplay.of(difficultyWithSong.ratingClass, difficultyWithSong.ratingClassAlias)
        return if (constant > 0) {
            constantTextParts(
                ratingClassDisplay = ratingClassDisplay,
                constant = constant,
                short = short,
            )
        } else {
            ratingTextParts(
                ratingClassDisplay = ratingClassDisplay,
                rating = difficultyWithSong.rating,
                ratingPlus = difficultyWithSong.ratingPlus,
                short = short,
            )
        }
    }
}
