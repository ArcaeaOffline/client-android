package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultClearType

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

internal object BestImageResultCardStyles {
    val verticalPadding = 8.dp
    val horizontalPadding = 12.dp

    val title =
        TextStyle(
            fontSize = 18.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
        )
    val artist =
        TextStyle(
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Normal,
        )
    val ratingClassValue = title.copy(fontFeatureSettings = "tnum")
    val ratingClassLabel = artist.copy(fontWeight = FontWeight.Medium)

    val score =
        TextStyle(
            fontSize = 24.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
        )
    val potentialLabel = artist.copy(fontWeight = FontWeight.Medium)
    val potential =
        TextStyle(
            fontSize = 19.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
        )
    val pfl =
        TextStyle(
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Normal,
            fontFeatureSettings = "tnum",
        )
    val date = pfl.copy(fontFeatureSettings = null)

    val index =
        TextStyle(
            fontSize = 64.sp,
            lineHeight = 60.sp,
            fontWeight = FontWeight.Black,
            fontFeatureSettings = "tnum",
        )
}

internal object BestImageHeaderStyles {
    val playerNameLabel =
        TextStyle(
            fontSize = 32.sp,
            fontWeight = FontWeight.Normal,
        )
    val playerName =
        TextStyle(
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
        )

    val label =
        TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Normal,
        )

    val value =
        TextStyle(
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
        )
}

internal object BestImageFooterStyles {
    val default =
        TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
        )
}
