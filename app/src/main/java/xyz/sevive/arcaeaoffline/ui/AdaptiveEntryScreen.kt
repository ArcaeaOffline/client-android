package xyz.sevive.arcaeaoffline.ui

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldScope
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import xyz.sevive.arcaeaoffline.ui.navigation.ListDetailNavigationContext
import xyz.sevive.arcaeaoffline.ui.navigation.LocalListDetailNavigationContext

/**
 * Template for tab entry screens.
 * Creates the [androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator] and coroutine scope,
 * provides [LocalListDetailNavigationContext], and delegates layout to [GeneralEntryScreen].
 *
 * [listPane] and [detailPane] can read navigation operations
 * from [LocalListDetailNavigationContext] without threading parameters.
 *
 * [initialDetailRoute] seeds the detail pane for a fresh composition (e.g. deep links);
 * `null` starts on the list pane alone.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AdaptiveEntryScreen(
    listPane: @Composable () -> Unit,
    detailPane: @Composable (route: String) -> Unit,
    extraPane: (@Composable (route: String) -> Unit)? = null,
    initialDetailRoute: String? = null,
) {
    // Autofocus moves focus to the first focusable child of the destination pane, which
    // may cause unintentional behavior on text fields.
    // See also https://issuetracker.google.com/issues/445720462
    val navigator =
        rememberListDetailPaneScaffoldNavigator<String>(
            scaffoldDirective = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()).withoutAutoFocus(),
        )
    val coroutineScope = rememberCoroutineScope()
    var detailPaneRoute by rememberSaveable { mutableStateOf(initialDetailRoute) }
    var extraPaneRoute by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (detailPaneRoute != null) {
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, detailPaneRoute!!)
        } else if (extraPaneRoute != null) {
            navigator.navigateTo(ListDetailPaneScaffoldRole.Extra, extraPaneRoute!!)
        }
    }

    val navContext =
        remember {
            ListDetailNavigationContext(
                navigator = navigator,
                coroutineScope = coroutineScope,
                setDetailRoute = { detailPaneRoute = it },
                setExtraRoute = { extraPaneRoute = it },
            )
        }

    CompositionLocalProvider(LocalListDetailNavigationContext provides navContext) {
        GeneralEntryScreen(
            navigator = navigator,
            listPane = { listPane() },
            detailPane = { route -> detailPane(route) },
            detailPaneRoute = detailPaneRoute,
            extraPane =
                extraPane?.let { fn ->
                    { _: ThreePaneScaffoldScope, route: String -> fn(route) }
                },
            extraPaneRoute = extraPaneRoute,
        )
    }
}

private fun PaneScaffoldDirective.withoutAutoFocus(): PaneScaffoldDirective =
    PaneScaffoldDirective(
        maxHorizontalPartitions = maxHorizontalPartitions,
        horizontalPartitionSpacerSize = horizontalPartitionSpacerSize,
        maxVerticalPartitions = maxVerticalPartitions,
        verticalPartitionSpacerSize = verticalPartitionSpacerSize,
        defaultPanePreferredWidth = defaultPanePreferredWidth,
        defaultPanePreferredHeight = defaultPanePreferredHeight,
        excludedBounds = excludedBounds,
        shouldAutoFocusCurrentDestination = false,
    )
