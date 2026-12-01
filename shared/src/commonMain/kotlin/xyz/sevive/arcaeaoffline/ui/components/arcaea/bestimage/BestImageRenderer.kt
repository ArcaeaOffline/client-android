package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaScoringMode
import xyz.sevive.arcaeaoffline.core.database.entities.DifficultyWithSong
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResultCalculated
import xyz.sevive.arcaeaoffline.core.database.repositories.PotentialGroups
import xyz.sevive.arcaeaoffline.ui.helpers.ArcaeaFormatters
import kotlin.time.Instant

data class ArcaeaBestImageRendererState(
    val playerName: String,
    val potentialGroups: PotentialGroups,
    val scoringMode: ArcaeaScoringMode,
    val playResultsCalculated: List<PlayResultCalculated>,
    val difficultyWithSongs: List<DifficultyWithSong>,
    val generatedAt: Instant,
)

internal data class BestImageResultItem(
    val index: Int,
    val playResultCalculated: PlayResultCalculated,
    val title: String,
    val artist: String,
    val ratingClassDisplay: ArcaeaRatingClassDisplay,
    val effectivePlayRating: Double,
)

@Composable
fun ArcaeaBestImageRenderer(
    state: ArcaeaBestImageRendererState,
    style: BestImageThemeConfig,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    CompositionLocalProvider(
        LocalDensity provides
            Density(
                density = density.density,
                fontScale = 1f,
            ),
    ) {
        BestImageTheme(style) {
            val headerParts =
                remember(state.scoringMode, state.potentialGroups) {
                    if (state.scoringMode == ArcaeaScoringMode.B50) {
                        listOf(
                            BestImageHeaderPart(
                                label = "B10",
                                value = ArcaeaFormatters.potentialToText(state.potentialGroups.b10.total / 10.0),
                                isNumeric = true,
                            ),
                            BestImageHeaderPart(
                                label = "B50",
                                value = ArcaeaFormatters.potentialToText(state.potentialGroups.b50.total / 50.0),
                                isNumeric = true,
                            ),
                        )
                    } else {
                        listOf(
                            BestImageHeaderPart(
                                label = "B30",
                                value = ArcaeaFormatters.potentialToText(state.potentialGroups.b30.total / 30.0),
                                isNumeric = true,
                            ),
                            BestImageHeaderPart(
                                label = "R10",
                                value = ArcaeaFormatters.potentialToText(state.potentialGroups.r10.total / 10.0),
                                isNumeric = true,
                            ),
                        )
                    }
                }

            val items =
                remember(state.playResultsCalculated, state.difficultyWithSongs, state.scoringMode) {
                    val dwsMap = state.difficultyWithSongs.associateBy { it.songId to it.ratingClass }
                    state.playResultsCalculated
                        .map { prc ->
                            val dws = dwsMap[prc.songId to prc.ratingClass]
                            BestImageResultItem(
                                index = 0,
                                playResultCalculated = prc,
                                title = dws?.title ?: prc.songId,
                                artist = dws?.artist ?: "-",
                                ratingClassDisplay = ArcaeaRatingClassDisplay.of(prc.ratingClass, dws?.ratingClassAlias),
                                effectivePlayRating =
                                    if (state.scoringMode == ArcaeaScoringMode.B50) {
                                        prc.playRatingWithClearBonus
                                    } else {
                                        prc.playRating
                                    },
                            )
                        }.sortedByDescending { it.effectivePlayRating }
                        .mapIndexed { i, item -> item.copy(index = i + 1) }
                }

            val playRatings = remember(items) { items.map { it.effectivePlayRating } }
            val ratingClassCounts =
                remember(items) {
                    items.groupingBy { it.ratingClassDisplay }.eachCount()
                }

            // TODO: pure/far/lost color tuning?

            Surface(modifier, color = BestImagePalette.current.background) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BestImageHeader(
                        playerName = state.playerName,
                        parts = headerParts,
                        playRatings = playRatings,
                        ratingClassCounts = ratingClassCounts,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    BestImageResultsGrid(
                        items = items,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    BestImageFooter(
                        generatedAt = state.generatedAt,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
