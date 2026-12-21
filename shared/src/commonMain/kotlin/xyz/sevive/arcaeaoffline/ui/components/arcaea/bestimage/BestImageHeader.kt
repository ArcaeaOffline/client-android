package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay

internal data class BestImageHeaderPart(
    val label: String,
    val value: String,
    val isNumeric: Boolean,
)

@Composable
internal fun BestImageHeader(
    playerName: String,
    parts: List<BestImageHeaderPart>,
    modifier: Modifier = Modifier,
    ratingClassCounts: Map<ArcaeaRatingClassDisplay, Int> = emptyMap(),
    playRatings: List<Double> = emptyList(),
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Player Bests",
                    style = BestImageTypography.Header.playerNameLabel,
                    color = BestImagePalette.current.textDim,
                )

                Text(
                    playerName,
                    style = BestImageTypography.Header.playerName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                parts.forEachIndexed { i, it ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            it.label,
                            style = BestImageTypography.Header.label,
                            color = BestImagePalette.current.textDim,
                        )
                        Text(
                            it.value,
                            style = BestImageTypography.Header.value.copy(fontFeatureSettings = if (it.isNumeric) "tnum" else null),
                        )
                    }

                    if (i < parts.size - 1) {
                        VerticalDivider(Modifier.height(36.dp))
                    }
                }
            }
        }

        BestImageHeaderRatingClassCounts(
            ratingClassCounts = ratingClassCounts,
            Modifier.width(BestImageDimensions.Header.ratingClassCountsWidth),
        )

        BestImageHeaderChart(
            playRatings = playRatings,
            Modifier.size(BestImageDimensions.Header.chartSize),
        )
    }
}

@Preview(name = "Light", group = "BestImage", widthDp = 1600)
@Composable
private fun BestImageHeaderPreview() {
    BestImageTheme(BestImageThemeConfig(isDark = false)) {
        Surface {
            BestImageHeader(
                playerName = "283375",
                parts =
                    listOf(
                        BestImageHeaderPart(label = "B10", value = "12.789", isNumeric = true),
                        BestImageHeaderPart(label = "B50", value = "12.345", isNumeric = true),
                        BestImageHeaderPart(label = "Wow", value = "testing", isNumeric = false),
                    ),
                ratingClassCounts = headerRatingClassCountsPreviewData(),
                playRatings = headerChartPreviewData(),
                modifier = Modifier.padding(8.dp),
            )
        }
    }
}
