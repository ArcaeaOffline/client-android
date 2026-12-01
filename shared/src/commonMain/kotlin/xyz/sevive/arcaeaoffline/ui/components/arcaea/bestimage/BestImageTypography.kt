package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal object BestImageTypography {
    object Header {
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

        val ratingClassCount =
            TextStyle(
                fontSize = 14.sp,
                lineHeight = 14.sp,
            )
        val chartAxisLabel =
            TextStyle(
                fontSize = 10.sp,
            )
    }

    object ResultCard {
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

    object Footer {
        val default =
            TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
            )
    }
}
