package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.cartesian.VicoZoomState
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.vicoTheme
import xyz.sevive.arcaeaoffline.ui.theme.isSystemInDarkTheme
import kotlin.math.max
import kotlin.random.Random

private val LabelPlacer = HorizontalAxis.ItemPlacer.aligned({ 5 })

// `aligned` 默认按标签宽度自动放大取值间隔以避免标签重叠，spacing=1 时也会跳过刻度。
private val LinePlacer =
    HorizontalAxis.ItemPlacer.aligned(spacing = { 1 }, addExtremeLabelPadding = false)

private val SubtickHorizontalPlacer =
    object : HorizontalAxis.ItemPlacer by LabelPlacer {
        override fun getLineValues(
            context: CartesianDrawingContext,
            visibleXRange: ClosedFloatingPointRange<Double>,
            fullXRange: ClosedFloatingPointRange<Double>,
            maxLabelWidth: Float,
        ): List<Double> = LinePlacer.getLabelValues(context, visibleXRange, fullXRange, maxLabelWidth)
    }

internal fun headerChartPreviewData(): List<Double> =
    buildList {
        var value = 12.999
        repeat(15) {
            add(value)
            value -= 0.02
        }

        value -= 0.05
        repeat(35) {
            add(value)
            value -= Random.nextDouble(0.02, 0.1)
        }
    }

@Composable
internal fun BestImageHeaderChart(
    playRatings: List<Double>,
    modifier: Modifier = Modifier,
) {
    if (playRatings.isEmpty()) return

    val rawMin = max(playRatings.min(), 0.0)
    val rawMax = max(playRatings.max(), 0.0)
    val (minY, maxY) =
        if (rawMin == rawMax) {
            max(rawMin - 0.15, 0.0) to (rawMax + 0.15)
        } else {
            rawMin to rawMax
        }
    val zoom = Zoom.x(playRatings.size.toDouble())

    CartesianChartHost(
        chart =
            rememberCartesianChart(
                rememberLineCartesianLayer(
                    lineProvider =
                        LineCartesianLayer.LineProvider.series(
                            listOf(
                                LineCartesianLayer.rememberLine(
                                    areaFill =
                                        LineCartesianLayer.AreaFill.single(
                                            Fill(
                                                Brush.verticalGradient(
                                                    0.2f to BestImagePalette.current.text.copy(alpha = 0.25f),
                                                    1f to Color.Transparent,
                                                ),
                                            ),
                                        ),
                                ),
                            ),
                        ),
                    rangeProvider =
                        CartesianLayerRangeProvider.fixed(
                            minY = minY,
                            maxY = maxY,
                        ),
                ),
                startAxis =
                    VerticalAxis.rememberStart(
                        itemPlacer = VerticalAxis.ItemPlacer.count({ 4 }),
                    ),
                bottomAxis =
                    HorizontalAxis.rememberBottom(
                        valueFormatter =
                            CartesianValueFormatter { _, value, _ ->
                                "#" + value.toInt().toString().padStart(2, '0')
                            },
                        itemPlacer = SubtickHorizontalPlacer,
                        label =
                            rememberAxisLabelComponent(
                                style = BestImageTypography.Header.chartAxisLabel.copy(color = vicoTheme.textColor),
                            ),
                        tickLength = 2.dp,
                        guideline =
                            rememberAxisGuidelineComponent(
                                fill = Fill(vicoTheme.lineColor.copy(alpha = 0.2f)),
                                thickness = 1.dp,
                                shape = RectangleShape,
                            ),
                    ),
            ),
        model =
            CartesianChartModel(
                LineCartesianLayerModel.build {
                    series(
                        x = (1..playRatings.size).toList(),
                        y = playRatings,
                    )
                },
            ),
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        zoomState = VicoZoomState(zoomEnabled = true, initialZoom = zoom, minZoom = zoom, maxZoom = zoom),
        modifier = modifier,
    )
}

@Preview(name = "Light", group = "BestImage")
@Preview(name = "Dark", group = "BestImage", uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
private fun BestImageHeaderChartPreview() {
    BestImageTheme(BestImageThemeConfig(isDark = isSystemInDarkTheme())) {
        Surface {
            BestImageHeaderChart(
                playRatings = headerChartPreviewData(),
                modifier = Modifier.size(BestImageDimensions.Header.chartSize).padding(8.dp),
            )
        }
    }
}
