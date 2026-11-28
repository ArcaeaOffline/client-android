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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.hct.Hct
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultClearType
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaPlayResultModifier
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClass
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaScoringMode
import xyz.sevive.arcaeaoffline.core.database.entities.ChartInfo
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResult
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResultCalculated
import xyz.sevive.arcaeaoffline.ui.components.rememberRatingClassAccent
import xyz.sevive.arcaeaoffline.ui.helpers.ArcaeaFormatters
import xyz.sevive.arcaeaoffline.ui.theme.ArcaeaOfflineTheme
import xyz.sevive.arcaeaoffline.ui.theme.LocalArcaeaColors
import xyz.sevive.arcaeaoffline.ui.theme.isSystemInDarkTheme
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Composable
private fun ClearTypeBadge(
    clearType: ArcaeaPlayResultClearType?,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = ClearTypeBadgeColors.of(clearType)
    val shape = RoundedCornerShape(4.dp)
    val textColor =
        remember(colors.base, isDark) {
            Color(
                Hct
                    .fromInt(colors.base.toArgb())
                    .withChroma(if (isDark) 120.0 else 40.0)
                    .withTone(if (isDark) 65.0 else 40.0)
                    .toInt(),
            )
        }

    Box(
        modifier
            .alpha(if (clearType == null) 0.6f else 1f)
            .width(24.dp)
            .height(24.dp)
            .background(colors.backgroundBrush, shape, if (isDark) 0.28f else 0.14f)
            .border(1.dp, colors.backgroundBrush, shape),
    ) {
        Text(
            clearType?.toShortDisplayString() ?: "?",
            Modifier.padding(vertical = 2.dp).align(Alignment.Center),
            color = textColor,
            style = BestImageResultCardStyles.pfl,
            fontWeight = FontWeight.Bold,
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
    val baseStyle = BestImageResultCardStyles.pfl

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
fun BestImageResultCard(
    index: Int,
    playResultCalculated: PlayResultCalculated,
    ratingClassAlias: Int?,
    scoringMode: ArcaeaScoringMode,
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
) {
    val ratingClassDisplay = ArcaeaRatingClassDisplay.of(playResultCalculated.ratingClass, ratingClassAlias)
    val (ratingClass, value) =
        ArcaeaFormatters.constantTextParts(
            ratingClassDisplay,
            constant = playResultCalculated.chartInfo.constant,
            short = true,
        )
    val accent = rememberRatingClassAccent(ratingClassDisplay)
    val datetimeFormatter = remember { LocalDateTime.Formats.ISO }
    val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Box {
            Text(
                text =
                    buildAnnotatedString {
                        withStyle(BestImageResultCardStyles.index.copy(fontSize = 48.sp).toSpanStyle()) {
                            append("#")
                        }
                        withStyle(BestImageResultCardStyles.index.toSpanStyle()) {
                            append(index.toString().padStart(2, '0'))
                        }
                    },
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 10.dp),
                softWrap = false,
            )

            Column {
                Box(Modifier.background(accent.backgroundBrush, alpha = 0.616f)) {
                    Row(
                        Modifier.padding(
                            horizontal = BestImageResultCardStyles.horizontalPadding,
                            vertical = BestImageResultCardStyles.verticalPadding,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                title,
                                style = BestImageResultCardStyles.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                artist,
                                style = BestImageResultCardStyles.artist,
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
                                style = BestImageResultCardStyles.title.copy(fontFeatureSettings = "tnum"),
                                color = accent.textColor,
                                softWrap = false,
                            )
                            Text(
                                ratingClass,
                                style = BestImageResultCardStyles.artist.copy(fontWeight = FontWeight.SemiBold),
                                color = accent.textColor.copy(alpha = 0.85f),
                                softWrap = false,
                            )
                        }
                    }
                }

                Row(
                    Modifier
                        .padding(horizontal = BestImageResultCardStyles.horizontalPadding)
                        .padding(top = 12.dp, bottom = 8.dp),
                ) {
                    Text(
                        ArcaeaFormatters.score(playResultCalculated.score),
                        Modifier.weight(1f).alignByBaseline(),
                        style = BestImageResultCardStyles.score,
                    )

                    Text(
                        buildAnnotatedString {
                            withStyle(
                                BestImageResultCardStyles.artist
                                    .toSpanStyle()
                                    .copy(color = secondaryColor, fontWeight = FontWeight.Medium),
                            ) {
                                append("PTT ")
                            }
                            withStyle(BestImageResultCardStyles.potential.toSpanStyle()) {
                                append(
                                    ArcaeaFormatters.potentialToText(
                                        if (scoringMode == ArcaeaScoringMode.B30_R10) {
                                            playResultCalculated.playRating
                                        } else {
                                            playResultCalculated.playRatingWithClearBonus
                                        },
                                    ),
                                )
                            }
                        },
                        Modifier.alignByBaseline(),
                    )
                }

                Row(
                    Modifier
                        .padding(horizontal = BestImageResultCardStyles.horizontalPadding)
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClearTypeBadge(
                        clearType = playResultCalculated.clearType,
                        isDark = isSystemInDarkTheme(),
                    )

                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DetailLabelValue("P", playResultCalculated.pure, LocalArcaeaColors.current.pure)
                            DetailLabelValue("F", playResultCalculated.far, LocalArcaeaColors.current.far)
                            DetailLabelValue("L", playResultCalculated.lost, LocalArcaeaColors.current.lost)
                            playResultCalculated.maxRecall?.let { mr ->
                                DetailLabelValue("MR", mr, secondaryColor)
                            }
                        }

                        Text(
                            playResultCalculated.date?.let { date ->
                                datetimeFormatter.format(date.toLocalDateTime(TimeZone.currentSystemDefault()))
                            } ?: "No date",
                            style = BestImageResultCardStyles.pfl,
                            color = secondaryColor.copy(alpha = 0.7f),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun BestImageResultCardPreview() {
    ArcaeaOfflineTheme {
        Surface {
            BestImageResultCard(
                index = 1,
                modifier = Modifier.width(300.dp),
                ratingClassAlias = null,
                scoringMode = ArcaeaScoringMode.B50,
                title = "Very very loooooooooooooooooong title",
                artist = "ArtistLooooong1 feat. ArtistLoooooooooooooooooooooooooooooong2",
                playResultCalculated =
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
                    ),
            )
        }
    }
}

@OptIn(ExperimentalGridApi::class)
@PreviewLightDark
@Composable
private fun ClearTypeBadgesPreview() {
    ArcaeaOfflineTheme {
        Surface {
            Grid({
                repeat(4) { column(50.dp) }
                repeat(2) { row(30.dp) }
            }) {
                ArcaeaPlayResultClearType.entries.forEach {
                    ClearTypeBadge(
                        clearType = it,
                        isDark = isSystemInDarkTheme(),
                        modifier = Modifier.gridItem(alignment = Alignment.Center),
                    )
                }

                ClearTypeBadge(
                    clearType = null,
                    isDark = isSystemInDarkTheme(),
                    modifier = Modifier.gridItem(alignment = Alignment.Center),
                )
            }
        }
    }
}
