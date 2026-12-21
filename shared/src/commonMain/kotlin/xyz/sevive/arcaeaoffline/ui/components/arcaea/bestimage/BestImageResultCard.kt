package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultClearType
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultModifier
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClass
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.core.database.entities.ChartInfo
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResult
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResultCalculated
import xyz.sevive.arcaeaoffline.resources.Res
import xyz.sevive.arcaeaoffline.resources.play_result_no_date
import xyz.sevive.arcaeaoffline.ui.helpers.ArcaeaFormatters
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val CARD_VERTICAL_PADDING = 8.dp
private val CARD_HORIZONTAL_PADDING = 12.dp

@Composable
private fun ClearTypeBadge(
    clearType: ArcaeaPlayResultClearType?,
    modifier: Modifier = Modifier,
) {
    val colors = BestImagePalette.current.clearTypeBadges.getValue(clearType)
    val textStyle =
        TextStyle(
            color = colors.textColor,
            fontSize = BestImageTypography.ResultCard.pfl.fontSize,
            lineHeight = BestImageTypography.ResultCard.pfl.fontSize,
            fontWeight = FontWeight.Bold,
        )
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier
            .alpha(if (clearType == null) 0.6f else 1f)
            .width(24.dp)
            .height(24.dp)
            .background(colors.fillBrush, shape)
            .border(1.dp, colors.borderBrush, shape),
    ) {
        Text(
            clearType?.toShortDisplayString() ?: "?",
            Modifier.padding(vertical = 2.dp).align(Alignment.Center),
            style = textStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
        )
    }
}

@Composable
private fun DetailLabelValue(
    label: String,
    value: Int?,
    labelColor: Color,
) {
    val baseStyle = BestImageTypography.ResultCard.pfl

    Text(
        buildAnnotatedString {
            withStyle(baseStyle.toParagraphStyle()) {
                withStyle(baseStyle.toSpanStyle().copy(color = labelColor, fontWeight = FontWeight.Bold)) {
                    append("$label ")
                }
                withStyle(baseStyle.toSpanStyle()) {
                    append(value?.toString() ?: "-")
                }
            }
        },
    )
}

@Composable
internal fun BestImageResultCard(
    item: BestImageResultItem,
    formatDateTime: (Instant) -> String,
    modifier: Modifier = Modifier,
) {
    val playResultCalculated = item.playResultCalculated
    val (ratingClass, value) =
        ArcaeaFormatters.constantTextParts(
            item.ratingClassDisplay,
            constant = playResultCalculated.chartInfo.constant,
            short = true,
        )
    val palette = BestImagePalette.current
    val accent = palette.ratingAccents.getValue(item.ratingClassDisplay)
    val secondaryColor = palette.textDim

    Card(
        modifier = modifier,
        shape = BestImageDimensions.ResultCard.shape,
        colors = CardDefaults.cardColors(containerColor = palette.cardBackground),
        border = BorderStroke(1.dp, palette.cardOutline),
    ) {
        Box {
            Text(
                text =
                    buildAnnotatedString {
                        val baseStyle = BestImageTypography.ResultCard.index.toSpanStyle()
                        withStyle(baseStyle.copy(fontSize = baseStyle.fontSize * 0.75)) {
                            append("#")
                        }
                        withStyle(baseStyle) {
                            append(item.index.toString().padStart(2, '0'))
                        }
                    },
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        // overflow by design
                        .offset(x = 6.dp, y = 16.dp),
                softWrap = false,
                color = palette.watermark,
            )

            Column {
                Box(Modifier.background(accent.backgroundBrush, alpha = 0.616f)) {
                    Row(
                        Modifier.padding(
                            horizontal = CARD_HORIZONTAL_PADDING,
                            vertical = CARD_VERTICAL_PADDING,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                item.title,
                                style = BestImageTypography.ResultCard.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                item.artist,
                                style = BestImageTypography.ResultCard.artist,
                                color = secondaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                value,
                                style = BestImageTypography.ResultCard.ratingClassValue,
                                color = accent.textColor,
                                softWrap = false,
                            )
                            Text(
                                ratingClass,
                                style = BestImageTypography.ResultCard.ratingClassLabel,
                                color = accent.textColor.copy(alpha = 0.85f),
                                softWrap = false,
                            )
                        }
                    }
                }

                Row(
                    Modifier
                        .padding(horizontal = CARD_HORIZONTAL_PADDING)
                        .padding(top = 12.dp, bottom = 8.dp),
                ) {
                    Text(
                        ArcaeaFormatters.score(playResultCalculated.score),
                        Modifier.weight(1f).alignByBaseline(),
                        style = BestImageTypography.ResultCard.score,
                    )

                    Text(
                        buildAnnotatedString {
                            withStyle(
                                BestImageTypography.ResultCard.potentialLabel
                                    .toSpanStyle()
                                    .copy(color = secondaryColor),
                            ) {
                                append("PTT ")
                            }
                            withStyle(BestImageTypography.ResultCard.potential.toSpanStyle()) {
                                append(ArcaeaFormatters.potentialToText(item.effectivePlayRating))
                            }
                        },
                        Modifier.alignByBaseline(),
                    )
                }

                Row(
                    Modifier
                        .padding(horizontal = CARD_HORIZONTAL_PADDING)
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClearTypeBadge(
                        clearType = playResultCalculated.clearType,
                    )

                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DetailLabelValue("P", playResultCalculated.pure, palette.pure)
                            DetailLabelValue("F", playResultCalculated.far, palette.far)
                            DetailLabelValue("L", playResultCalculated.lost, palette.lost)
                            playResultCalculated.maxRecall?.let { mr ->
                                DetailLabelValue("MR", mr, secondaryColor)
                            }
                        }

                        Text(
                            playResultCalculated.date?.let(formatDateTime) ?: stringResource(Res.string.play_result_no_date),
                            style = BestImageTypography.ResultCard.date,
                            color = secondaryColor,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Light", group = "BestImage")
@Composable
private fun BestImageResultCardPreviewLight() {
    BestImageResultCardPreviewContent(BestImageThemeConfig(isDark = false))
}

@Preview(name = "Dark", group = "BestImage")
@Composable
private fun BestImageResultCardPreviewDark() {
    BestImageResultCardPreviewContent(BestImageThemeConfig(isDark = true))
}

@Preview(name = "Light / Custom Seed", group = "BestImage")
@Composable
private fun BestImageResultCardPreviewCustomSeed() {
    BestImageResultCardPreviewContent(BestImageThemeConfig(isDark = false, seed = Color(0xFF30405A)))
}

@Composable
private fun BestImageResultCardPreviewContent(style: BestImageThemeConfig) {
    val prc =
        PlayResultCalculated(
            playResult =
                PlayResult(
                    id = 1,
                    uuid = Uuid.generateV4(),
                    songId = "testify",
                    ratingClass = ArcaeaRatingClass.BEYOND,
                    score = 10_002_221,
                    pure = 2221,
                    far = 0,
                    lost = 0,
                    date = Instant.fromEpochSeconds(2221),
                    maxRecall = 2221,
                    modifier = ArcaeaPlayResultModifier.HARD,
                    clearType = ArcaeaPlayResultClearType.PURE_MEMORY,
                    comment = null,
                ),
            chartInfo =
                ChartInfo(
                    songId = "testify",
                    ratingClass = ArcaeaRatingClass.BEYOND,
                    notes = 2221,
                    constant = 120,
                ),
        )

    BestImageTheme(style) {
        Surface {
            BestImageResultCard(
                item =
                    BestImageResultItem(
                        index = 1,
                        playResultCalculated = prc,
                        title = "Very very loooooooooooooooooong title",
                        artist = "ArtistLooooong1 feat. ArtistLoooooooooooooooooooooooooooooong2",
                        ratingClassDisplay = ArcaeaRatingClassDisplay.BEYOND,
                        effectivePlayRating = prc.playRatingWithClearBonus,
                    ),
                formatDateTime = Instant::formatAsFixedDateTime,
                modifier = Modifier.width(BestImageDimensions.ResultCard.width),
            )
        }
    }
}

@Preview(name = "Light", group = "BestImage")
@Composable
private fun ClearTypeBadgesPreviewLight() {
    ClearTypeBadgesPreviewContent(BestImageThemeConfig(isDark = false))
}

@Preview(name = "Dark", group = "BestImage")
@Composable
private fun ClearTypeBadgesPreviewDark() {
    ClearTypeBadgesPreviewContent(BestImageThemeConfig(isDark = true))
}

@OptIn(ExperimentalGridApi::class)
@Composable
private fun ClearTypeBadgesPreviewContent(style: BestImageThemeConfig) {
    BestImageTheme(style) {
        Surface {
            Grid({
                repeat(4) { column(40.dp) }
                repeat(2) { row(40.dp) }
            }) {
                ArcaeaPlayResultClearType.entries.forEach {
                    ClearTypeBadge(
                        clearType = it,
                        modifier = Modifier.gridItem(alignment = Alignment.Center),
                    )
                }

                ClearTypeBadge(
                    clearType = null,
                    modifier = Modifier.gridItem(alignment = Alignment.Center),
                )
            }
        }
    }
}
