package xyz.sevive.arcaeaoffline.core.constants

val ArcaeaPlayResultClearTypeRange = 0..5

enum class ArcaeaPlayResultClearType(
    val value: Int,
) {
    TRACK_LOST(0),
    NORMAL_CLEAR(1),
    FULL_RECALL(2),
    PURE_MEMORY(3),
    EASY_CLEAR(4),
    HARD_CLEAR(5),
    ;

    fun toDisplayString(): String =
        when (this) {
            TRACK_LOST -> "Track Lost"
            NORMAL_CLEAR -> "Normal Clear"
            FULL_RECALL -> "Full Recall"
            PURE_MEMORY -> "Pure Memory"
            EASY_CLEAR -> "Easy Clear"
            HARD_CLEAR -> "Hard Clear"
        }

    fun toShortDisplayString(): String =
        when (this) {
            TRACK_LOST -> "TL"
            NORMAL_CLEAR -> "NC"
            EASY_CLEAR -> "EC"
            HARD_CLEAR -> "HC"
            FULL_RECALL -> "FR"
            PURE_MEMORY -> "PM"
        }

    companion object {
        fun fromInt(clearTypeInt: Int): ArcaeaPlayResultClearType {
            assert(
                clearTypeInt in ArcaeaPlayResultClearTypeRange,
            ) { "clearTypeInt should be within the range of [0, 5]" }

            return entries.find { it.value == clearTypeInt } ?: throw IllegalArgumentException()
        }
    }
}
