package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlin.time.Instant

@OptIn(ExperimentalGridApi::class)
@Composable
internal fun BestImageResultsGrid(
    items: List<BestImageResultItem>,
    formatDateTime: (Instant) -> String,
    modifier: Modifier = Modifier,
) {
    Grid(
        config = {
            with(BestImageDimensions.ResultsGrid) {
                repeat(COLUMN_COUNT) { column(BestImageDimensions.ResultCard.width) }
                repeat(rowsOf(items.size)) { row(GridTrackSize.Auto) }
                rowGap(rowGap)
                columnGap(columnGap)
            }
        },
        modifier = modifier,
    ) {
        items.forEach { item ->
            BestImageResultCard(item = item, formatDateTime = formatDateTime)
        }
    }
}
