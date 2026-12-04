package xyz.sevive.arcaeaoffline.core.constants

enum class ArcaeaRatingClassDisplay(
    val ratingClass: ArcaeaRatingClass,
    val alias: Int? = null,
) {
    PAST(ArcaeaRatingClass.PAST),
    PRESENT(ArcaeaRatingClass.PRESENT),
    FUTURE(ArcaeaRatingClass.FUTURE),
    BEYOND(ArcaeaRatingClass.BEYOND),
    ETERNAL(ArcaeaRatingClass.ETERNAL),
    INSCRIBED(ArcaeaRatingClass.BEYOND, alias = 1),
    ;

    fun toDisplayString() = this.name

    fun toShortDisplayString() =
        when (this) {
            PAST -> "PST"
            PRESENT -> "PRS"
            FUTURE -> "FTR"
            BEYOND -> "BYD"
            ETERNAL -> "ETR"
            INSCRIBED -> "INS"
        }

    companion object {
        fun ofOrNull(
            ratingClass: ArcaeaRatingClass,
            alias: Int? = null,
        ): ArcaeaRatingClassDisplay? = entries.find { it.ratingClass == ratingClass && it.alias == alias }

        fun of(
            ratingClass: ArcaeaRatingClass,
            alias: Int? = null,
        ): ArcaeaRatingClassDisplay =
            ofOrNull(ratingClass, alias)
                ?: entries.first { it.ratingClass == ratingClass && it.alias == null }
    }
}
