package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

@Composable
fun ArcaeaBestImageRenderer(
    state: ArcaeaBestImageRendererState,
    modifier: Modifier = Modifier,
) {
    val headerParts =
        remember(state.playerName, state.scoringMode, state.potentialGroups) {
            val base = mutableListOf(BestImageHeaderPart(label = "Player", value = state.playerName, isNumeric = false))

            base +=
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

            base.toList()
        }

    // TODO: custom text/bg color through LocalXxx...?
    // TODO: pure/far/lost color tuning?
    // TODO: manual light/dark theme?

    Surface(modifier, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BestImageHeader(
                parts = headerParts,
                modifier = Modifier.fillMaxWidth(),
            )

            BestImageResultsGrid(
                playResultsCalculated = state.playResultsCalculated,
                difficultyWithSongs = state.difficultyWithSongs,
                scoringMode = state.scoringMode,
                modifier = Modifier.fillMaxWidth(),
            )

            BestImageFooter(
                generatedAt = state.generatedAt,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
