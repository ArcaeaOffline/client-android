package xyz.sevive.arcaeaoffline.ui.screens.database.bestlist

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import xyz.sevive.arcaeaoffline.ui.SubScreenContainer
import xyz.sevive.arcaeaoffline.ui.SubScreenTopAppBar
import xyz.sevive.arcaeaoffline.ui.navigation.DatabaseSubScreen
import xyz.sevive.arcaeaoffline.ui.screens.EmptyScreen
import xyz.sevive.arcaeaoffline.ui.theme.spacing
import kotlin.math.round

@Composable
fun DatabaseBestListScreen(viewModel: DatabaseBestListViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showOptions by rememberSaveable { mutableStateOf(false) }
    if (showOptions) {
        AlertDialog(
            onDismissRequest = { showOptions = false },
            confirmButton = {},
            title = {
                AnimatedContent(
                    targetState = uiState.limit,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
                        } else {
                            slideInVertically { -it } + fadeIn() togetherWith slideOutVertically { it } + fadeOut()
                        } using SizeTransform(clip = true)
                    },
                    label = "optionLimit",
                ) {
                    Text(it.toString())
                }
            },
            text = {
                val limit = uiState.limit.toFloat()
                val state = remember { SliderState(limit, steps = 4, trackRange = 10.0f..60.0f) }
                state.value = limit
                Slider(
                    state = state,
                    onValueChange = { viewModel.setLimit(round(it).toInt()) },
                )
            },
        )
    }

    SubScreenContainer(
        topBar = {
            SubScreenTopAppBar(
                title = { Text(stringResource(DatabaseSubScreen.BestList.title)) },
                actions = {
                    IconButton(onClick = { viewModel.forceReload() }) {
                        Icon(Icons.Default.Refresh, null)
                    }
                    IconButton(onClick = { showOptions = true }) {
                        Icon(Icons.Default.Settings, null)
                    }
                },
            )
        },
    ) {
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        } else if (uiState.listItems.isEmpty()) {
            EmptyScreen(Modifier.fillMaxSize())
        } else {
            LazyColumn(
                contentPadding = PaddingValues(all = MaterialTheme.spacing.pagePadding),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            ) {
                items(uiState.listItems, key = { it.index }) {
                    DatabaseBestListItem(it, Modifier.animateItem())
                }
            }
        }
    }
}
