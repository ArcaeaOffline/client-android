package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultClearType
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.ui.theme.isSystemInDarkTheme
import kotlin.math.min
import kotlin.math.roundToInt

private object SkeletonValues {
    object Header {
        const val HEADER_PART_COUNT = 2
    }

    object ResultCard {
        val headerHeight = 54.dp
        val scoreRowHeight = 46.dp
        val bottomRowHeight = 42.dp
    }

    const val GLYPH_HEIGHT_FRACTION = 0.65f
    val TextBarShape = RoundedCornerShape(2.dp)
}

/** Fill of the rating class count bars, so the block reads like a real distribution. */
private val CountBarFractions = floatArrayOf(0.15f, 0.55f, 0.10f, 0.25f, 0.10f, 0.15f)

/**
 * A placeholder that mirrors the layout of [ArcaeaBestImageRenderer] for [itemCount] results and takes
 * its colors from [config].
 */
@Composable
fun BestImageSkeleton(
    config: BestImageThemeConfig,
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
        BestImageTheme(config) {
            Box(modifier) {
                Column(
                    Modifier
                        .fitToImage()
                        .background(BestImagePalette.current.background)
                        .padding(BestImageDimensions.pagePadding),
                    verticalArrangement = Arrangement.spacedBy(BestImageDimensions.sectionSpacing),
                ) {
                    SkeletonHeader(Modifier.fillMaxWidth())
                    SkeletonResultsGrid(itemCount, Modifier.fillMaxWidth())
                    SkeletonFooter(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/**
 * Measures the content at exactly [BestImageDimensions.imageWidth] and draws it scaled down to fit
 * the incoming width and height. Unbounded dimensions are not fitted; nothing is scaled up.
 */
private fun Modifier.fitToImage(): Modifier =
    layout { measurable, constraints ->
        val widthPx = BestImageDimensions.imageWidth.roundToPx()
        val placeable = measurable.measure(Constraints(minWidth = widthPx, maxWidth = widthPx))
        val scale = fitScale(placeable.width.toFloat(), placeable.height.toFloat(), constraints)
        val width = (placeable.width * scale).roundToInt()
        val height = (placeable.height * scale).roundToInt()

        layout(width, height) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0f)
            }
        }
    }

/** Largest scale at which a [width] x [height] content fits [constraints], at most 1. */
private fun fitScale(
    width: Float,
    height: Float,
    constraints: Constraints,
): Float {
    var scale = 1f
    if (constraints.maxWidth != Constraints.Infinity) scale = min(scale, constraints.maxWidth / width)
    if (constraints.maxHeight != Constraints.Infinity) scale = min(scale, constraints.maxHeight / height)
    return scale
}

@Composable
private fun SkeletonHeader(modifier: Modifier = Modifier) {
    val palette = BestImagePalette.current
    val typography = BestImageTypography.Header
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
                TextLine(typography.playerNameLabel, palette.textDim, Modifier.width(190.dp))
                TextLine(typography.playerName, palette.text, Modifier.width(280.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                repeat(SkeletonValues.Header.HEADER_PART_COUNT) { index ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextLine(typography.label, palette.textDim, Modifier.width(56.dp))
                        TextLine(typography.value, palette.text, Modifier.width(96.dp))
                    }
                    if (index < SkeletonValues.Header.HEADER_PART_COUNT - 1) {
                        VerticalDivider(Modifier.height(36.dp))
                    }
                }
            }
        }

        SkeletonRatingClassCounts(Modifier.width(BestImageDimensions.Header.ratingClassCountsWidth))
        SkeletonChart(Modifier.size(BestImageDimensions.Header.chartSize))
    }
}

@OptIn(ExperimentalGridApi::class)
@Composable
private fun SkeletonRatingClassCounts(modifier: Modifier = Modifier) {
    val palette = BestImagePalette.current
    val countStyle = BestImageTypography.Header.ratingClassCount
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
        ArcaeaRatingClassDisplay.entries.forEachIndexed { index, ratingClass ->
            val color = palette.ratingAccents.getValue(ratingClass).textColor
            TextLine(
                countStyle,
                color,
                Modifier
                    .gridItem(alignment = Alignment.CenterEnd)
                    .width(26.dp),
            )
            Track(
                fraction = CountBarFractions[index % CountBarFractions.size],
                color = color,
                modifier = Modifier.gridItem(alignment = Alignment.Center),
            )
            TextLine(
                countStyle,
                palette.textDim,
                Modifier
                    .gridItem(alignment = Alignment.CenterStart)
                    .width(14.dp),
            )
        }
    }
}

@Composable
private fun Track(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val palette = BestImagePalette.current
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(palette.textDim.copy(alpha = 0.15f), shape),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .background(color, shape),
        )
    }
}

@Composable
private fun SkeletonChart(modifier: Modifier = Modifier) {
    val palette = BestImagePalette.current
    val outline = palette.cardOutline
    val shape = RoundedCornerShape(4.dp)
    Canvas(
        modifier
            .background(palette.cardBackground, shape)
            .border(1.dp, outline, shape),
    ) {
        val width = size.width
        val height = size.height
        repeat(3) { index ->
            val y = height * (index + 1) / 4f
            drawLine(outline, Offset(0f, y), Offset(width, y), strokeWidth = 1.dp.toPx())
        }

        // A potential curve: starts high and flattens out towards the lower ranks.
        val path = Path()
        val steps = 48
        for (index in 0..steps) {
            val t = index / steps.toFloat()
            val x = width * t
            val y = height * (0.2f + 0.55f * t * t)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, palette.text.copy(alpha = 0.5f), style = Stroke(width = 2.dp.toPx()))
    }
}

@OptIn(ExperimentalGridApi::class)
@Composable
private fun SkeletonResultsGrid(
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    val ratingClasses = ArcaeaRatingClassDisplay.entries
    val clearTypes = ArcaeaPlayResultClearType.entries
    Grid(
        config = {
            with(BestImageDimensions.ResultsGrid) {
                repeat(COLUMN_COUNT) { column(BestImageDimensions.ResultCard.width) }
                repeat(rowsOf(itemCount)) { row(GridTrackSize.Auto) }
                rowGap(rowGap)
                columnGap(columnGap)
            }
        },
        modifier = modifier,
    ) {
        // Cycle through the classes and clear types so every accent and badge style shows up once.
        repeat(itemCount) { index ->
            SkeletonCard(
                ratingClass = ratingClasses[index % ratingClasses.size],
                clearType = clearTypes[(index / 2) % clearTypes.size],
                modifier = Modifier.gridItem(),
            )
        }
    }
}

@Composable
private fun SkeletonCard(
    ratingClass: ArcaeaRatingClassDisplay,
    clearType: ArcaeaPlayResultClearType,
    modifier: Modifier = Modifier,
) {
    val palette = BestImagePalette.current
    val accent = palette.ratingAccents.getValue(ratingClass)
    val badge = palette.clearTypeBadges.getValue(clearType)
    val typography = BestImageTypography.ResultCard
    val cardShape = BestImageDimensions.ResultCard.shape

    Column(
        modifier
            .background(palette.cardBackground, cardShape)
            .border(1.dp, palette.cardOutline, cardShape),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(SkeletonValues.ResultCard.headerHeight)
                .background(accent.backgroundBrush, alpha = 0.616f)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextLine(
                    typography.title,
                    palette.text,
                    Modifier.fillMaxWidth(0.65f),
                )
                TextLine(
                    typography.artist,
                    palette.textDim,
                    Modifier.fillMaxWidth(0.4f),
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextLine(
                    typography.ratingClassValue,
                    accent.textColor,
                    Modifier.width(40.dp),
                )
                TextLine(
                    typography.ratingClassLabel,
                    accent.textColor.copy(alpha = 0.85f),
                    Modifier.width(26.dp),
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .height(SkeletonValues.ResultCard.scoreRowHeight)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextLine(
                typography.score,
                palette.text,
                Modifier.width(96.dp),
            )
            Spacer(Modifier.weight(1f))
            TextLine(
                typography.potentialLabel,
                palette.textDim,
                Modifier.width(72.dp),
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .height(SkeletonValues.ResultCard.bottomRowHeight)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val badgeShape = RoundedCornerShape(4.dp)
            Box(
                Modifier
                    .size(24.dp)
                    .background(badge.fillBrush, badgeShape)
                    .border(1.dp, badge.borderBrush, badgeShape),
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        TextLine(
                            typography.pfl,
                            palette.textDim,
                            Modifier.width(28.dp),
                        )
                    }
                }
                TextLine(
                    typography.date,
                    palette.textDim,
                    Modifier.width(112.dp),
                )
            }
        }
    }
}

@Composable
private fun SkeletonFooter(modifier: Modifier = Modifier) {
    val palette = BestImagePalette.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        TextLine(BestImageTypography.Footer.default, palette.textDim, Modifier.width(300.dp))
        Spacer(Modifier.weight(1f))
        TextLine(BestImageTypography.Footer.default, palette.textDim, Modifier.width(170.dp))
    }
}

/**
 * A rounded block mimicking a line of text at [fontSize] and [lineHeight].
 *
 * [modifier] width must be set.
 */
@Composable
private fun TextLine(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    modifier: Modifier,
) {
    // sp equals dp since the font scale is pinned to 1f
    val fontSizeDp = if (fontSize.isSp) fontSize.value.dp else 16.dp
    val lineHeightDp = if (lineHeight.isSp) lineHeight.value.dp else fontSizeDp * 1.2f

    Box(modifier.height(lineHeightDp), contentAlignment = Alignment.CenterStart) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(fontSizeDp * SkeletonValues.GLYPH_HEIGHT_FRACTION)
                .background(color, SkeletonValues.TextBarShape),
        )
    }
}

@Composable
private fun TextLine(
    textStyle: TextStyle,
    color: Color,
    modifier: Modifier,
) {
    TextLine(
        fontSize = textStyle.fontSize,
        lineHeight = textStyle.lineHeight,
        color = color,
        modifier = modifier,
    )
}

@Preview(name = "Light", group = "BestImage", widthDp = 1600, heightDp = 1800)
@Preview(name = "Dark", group = "BestImage", widthDp = 1600, heightDp = 1800, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
private fun BestImageSkeletonPreview() {
    BestImageSkeleton(
        config = BestImageThemeConfig(isDark = isSystemInDarkTheme()),
        itemCount = 50,
    )
}
