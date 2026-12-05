package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridScope
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.ui.theme.isSystemInDarkTheme

internal fun headerRatingClassCountsPreviewData() =
    mapOf(
        ArcaeaRatingClassDisplay.PAST to 0,
        ArcaeaRatingClassDisplay.FUTURE to 36,
        ArcaeaRatingClassDisplay.INSCRIBED to 1,
        ArcaeaRatingClassDisplay.BEYOND to 6,
        ArcaeaRatingClassDisplay.PRESENT to 0,
        ArcaeaRatingClassDisplay.ETERNAL to 7,
    )

@OptIn(ExperimentalGridApi::class)
@Composable
internal fun BestImageHeaderRatingClassCounts(
    ratingClassCounts: Map<ArcaeaRatingClassDisplay, Int>,
    modifier: Modifier = Modifier,
) {
    val palette = BestImagePalette.current
    val sum = ratingClassCounts.values.sum()

    Grid(
        config = {
            column(GridTrackSize.MaxContent)
            column(1.fr)
            column(GridTrackSize.MaxContent)

            rowGap(2.dp)
            columnGap(8.dp)
        },
        modifier = modifier,
    ) {
        ArcaeaRatingClassDisplay.entries.forEach { rcd ->
            val count = ratingClassCounts[rcd] ?: 0
            val color =
                if (count > 0) {
                    palette.ratingAccents.getValue(rcd).textColor
                } else {
                    palette.textDim.copy(alpha = 0.15f)
                }

            Text(
                rcd.toShortDisplayString(),
                Modifier.gridItem(alignment = Alignment.CenterEnd),
                style = BestImageTypography.Header.ratingClassCount,
                color = color,
            )

            HorizontalChart(
                data = count,
                max = sum,
                color = color,
            )

            Text(
                count.toString(),
                Modifier.gridItem(alignment = Alignment.CenterStart),
                style = BestImageTypography.Header.ratingClassCount,
                color = color,
            )
        }
    }
}

@OptIn(ExperimentalGridApi::class)
@Composable
private fun GridScope.HorizontalChart(
    data: Int,
    max: Int,
    color: Color,
) {
    val fraction = if (max > 0) (data.toFloat() / max).coerceIn(0f, 1f) else 0f

    val palette = BestImagePalette.current
    val backgroundColor = palette.textDim.copy(alpha = if (data > 0) 0.15f else 0.08f)
    val shape = RoundedCornerShape(2.dp)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(backgroundColor, shape = shape)
                .gridItem(alignment = Alignment.Center),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color, shape = shape),
        )
    }
}

@Preview(name = "Light", group = "BestImage")
@Preview(name = "Dark", group = "BestImage", uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
private fun BestImageHeaderRatingClassCountsPreview() {
    BestImageTheme(BestImageThemeConfig(isDark = isSystemInDarkTheme())) {
        Surface {
            BestImageHeaderRatingClassCounts(
                ratingClassCounts = headerRatingClassCountsPreviewData(),
                modifier = Modifier.width(BestImageDimensions.Header.ratingClassCountsWidth).padding(8.dp),
            )
        }
    }
}
