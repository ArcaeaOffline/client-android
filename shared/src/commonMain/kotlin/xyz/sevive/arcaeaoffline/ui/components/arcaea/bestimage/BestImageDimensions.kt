package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

internal object BestImageDimensions {
    val pagePadding = 16.dp

    val sectionSpacing = 12.dp

    object Header {
        val ratingClassCountsWidth = 150.dp
        val chartSize = DpSize(432.dp, 144.dp)
    }

    object ResultsGrid {
        const val COLUMN_COUNT = 5
        val columnGap = 16.dp
        val rowGap = 14.dp

        fun rowsOf(itemCount: Int): Int = (itemCount + COLUMN_COUNT - 1) / COLUMN_COUNT
    }

    object ResultCard {
        val width = 300.dp
        val shape = RoundedCornerShape(10.dp)
    }

    /** **Estimated** width of best image. */
    val imageWidth: Dp
        get() = pagePadding * 2 + ResultCard.width * ResultsGrid.COLUMN_COUNT + ResultsGrid.columnGap * (ResultsGrid.COLUMN_COUNT - 1)
}

val BestImageEstimatedWidth
    get() = BestImageDimensions.imageWidth
