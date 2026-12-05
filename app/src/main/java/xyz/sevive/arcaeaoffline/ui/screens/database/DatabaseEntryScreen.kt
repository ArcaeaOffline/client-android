package xyz.sevive.arcaeaoffline.ui.screens.database

import androidx.compose.runtime.Composable
import xyz.sevive.arcaeaoffline.ui.AdaptiveEntryScreen
import xyz.sevive.arcaeaoffline.ui.navigation.DatabaseSubScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.addplayresult.DatabaseAddPlayResultScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.DatabaseBestImageScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.bestlist.DatabaseBestListScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.deduplicator.DatabaseDeduplicatorScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.playdata.DatabasePlayDataScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.playresultlist.DatabasePlayResultListScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.r30list.DatabaseR30ListScreen

@Composable
fun DatabaseEntryScreen() =
    AdaptiveEntryScreen(
        listPane = { DatabaseNavEntry() },
        detailPane = { route ->
            when (route) {
                DatabaseSubScreen.PlayData.route -> DatabasePlayDataScreen()
                DatabaseSubScreen.AddPlayResult.route -> DatabaseAddPlayResultScreen()
                DatabaseSubScreen.ScoreList.route -> DatabasePlayResultListScreen()
                DatabaseSubScreen.BestList.route -> DatabaseBestListScreen()
                DatabaseSubScreen.BestImage.route -> DatabaseBestImageScreen()
                DatabaseSubScreen.R30.route -> DatabaseR30ListScreen()
                DatabaseSubScreen.Deduplicator.route -> DatabaseDeduplicatorScreen()
            }
        },
    )
