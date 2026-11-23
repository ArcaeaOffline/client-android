package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultClearType

internal enum class ClearTypeBadgeColors(
    val base: Color,
    val backgroundBrush: Brush,
) {
    TRACK_LOST(
        Color(0xFFA73E5E),
        Brush.verticalGradient(listOf(Color(0xFF722740), Color(0xFFB44566))),
    ),

    NORMAL_CLEAR(
        Color(0xFF623263),
        Brush.verticalGradient(listOf(Color(0xFF54275A), Color(0xFF804D7A))),
    ),
    EASY_CLEAR(
        Color(0xFF29707B),
        Brush.verticalGradient(listOf(Color(0xFF16464C), Color(0xFF286E78))),
    ),
    HARD_CLEAR(
        Color(0xFF7D0B31),
        Brush.verticalGradient(listOf(Color(0xFF7D0B31), Color(0xFFBD6283))),
    ),
    FULL_RECALL(
        Color(0xFF772A7A),
        Brush.verticalGradient(listOf(Color(0xFF52274D), Color(0xFF772979))),
    ),
    PURE_MEMORY(
        Color(0xFF257D9B),
        Brush.verticalGradient(listOf(Color(0xFF257D9B), Color(0xFF524C8C))),
    ),
    UNKNOWN(
        Color(0xFF9E9E9E),
        Brush.verticalGradient(listOf(Color(0xFF9E9E9E), Color(0xFF9E9E9E))),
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

internal object ArcaeaBestImageCardTextStyles {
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
    val score =
        TextStyle(
            fontSize = 24.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
        )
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

    val indexNew
        @Composable
        get() =
            TextStyle(
                fontSize = 58.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.065f),
            )
}
