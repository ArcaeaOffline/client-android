package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaScoringMode
import xyz.sevive.arcaeaoffline.core.database.entities.DifficultyWithSong
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResultCalculated
import kotlin.math.ceil

@OptIn(ExperimentalGridApi::class)
@Composable
fun BestImageResultsGrid(
    playResultsCalculated: List<PlayResultCalculated>,
    difficultyWithSongs: List<DifficultyWithSong>,
    scoringMode: ArcaeaScoringMode,
    modifier: Modifier = Modifier,
) {
    val items =
        remember(playResultsCalculated) {
            playResultsCalculated.sortedByDescending {
                if (scoringMode == ArcaeaScoringMode.B30_R10) {
                    it.playRating
                } else {
                    it.playRatingWithClearBonus
                }
            }
        }

    val dwsMap =
        remember(difficultyWithSongs) {
            difficultyWithSongs.associateBy { (it.songId to it.ratingClass) }
        }

    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides
            Density(
                density = density.density,
                fontScale = 1f,
            ),
    ) {
        Grid(
            {
                repeat(5) { column(300.dp) }
                repeat(ceil(playResultsCalculated.size / 5.0).toInt()) { row(GridTrackSize.Auto) }
                rowGap(14.dp)
                columnGap(16.dp)
            },
            modifier =
                modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(16.dp),
        ) {
            items.forEachIndexed { i, prc ->
                val dws = dwsMap[prc.songId to prc.ratingClass]

                BestImageResultCard(
                    index = i + 1,
                    playResultCalculated = prc,
                    ratingClassAlias = dws?.ratingClassAlias,
                    scoringMode = scoringMode,
                    title = dws?.title ?: prc.songId,
                    artist = dws?.artist ?: "-",
                )
            }
        }
    }
}
