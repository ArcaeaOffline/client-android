package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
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
            repeat(5) { column(BestImageDimensions.ResultCard.width) }
            repeat(ceil(items.size / 5.0).toInt()) { row(GridTrackSize.Auto) }
            rowGap(14.dp)
            columnGap(16.dp)
        },
        modifier = modifier,
    ) {
        items.forEach { item ->
            BestImageResultCard(item = item, formatDateTime = formatDateTime)
        }
    }
}
