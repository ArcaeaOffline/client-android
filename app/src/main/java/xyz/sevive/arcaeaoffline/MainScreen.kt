package xyz.sevive.arcaeaoffline

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import xyz.sevive.arcaeaoffline.ui.navigation.MainNavigationGraph
import xyz.sevive.arcaeaoffline.ui.navigation.MainScreen

internal fun mainNavControllerNavigateToRoute(
    navController: NavController,
    route: String,
) {
    navController.navigate(route) {
        navController.graph.startDestinationRoute?.let { screenRoute ->
            popUpTo(screenRoute) {
                saveState = true
            }
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    initialNavigateRoute: String? = null,
) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentRouteRoot = currentRoute?.split("/")

    // The intent extra survives activity recreation (rotation, process-death restore, etc.),
    // so consuming the initial route to prevent unexpected extra navigations.
    // A new jump recreates the activity via CLEAR_TOP, which starts with fresh state.
    var initialRouteConsumed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(initialNavigateRoute) {
        val route = initialNavigateRoute ?: return@LaunchedEffect
        if (initialRouteConsumed) return@LaunchedEffect
        val tabRoute = route.substringBefore('/')
        if (MainScreen.entries.none { it.route == tabRoute }) return@LaunchedEffect

        // Navigate with a fresh tab stack:
        // 1. Omit restoreState: prevents restoring a stale nested/detail destination instead of this fresh entry.
        // 2. popUpTo(startRoute, inclusive = true): replaces the initial root so pressing Back exits directly
        //    to the caller activity, while saving the start destination's state for subsequent tab switches.
        val startRoute = navController.graph.startDestinationRoute ?: return@LaunchedEffect
        navController.navigate(tabRoute) {
            popUpTo(startRoute) {
                saveState = true
                inclusive = true
            }
            launchSingleTop = true
        }

        initialRouteConsumed = true
    }

    val navigationSuiteColors =
        NavigationSuiteDefaults.colors(
            navigationBarContainerColor = MaterialTheme.colorScheme.inverseOnSurface,
            navigationRailContainerColor = MaterialTheme.colorScheme.inverseOnSurface,
        )

    val navigationSuiteState = rememberNavigationSuiteScaffoldState()

    // TODO: ok its not dependency upgrade can solve wtf we need further investigation like how navigation bars hide and why keyboard no direct cover but raises nav bar like why bro
    // anyway hides navbar when keyboard active so bottom textfields dont have a really weird gap between it and ime keyboard
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val defaultLayoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2())
    LaunchedEffect(isImeVisible, defaultLayoutType) {
        if (isImeVisible && defaultLayoutType == NavigationSuiteType.NavigationBar) {
            navigationSuiteState.hide()
        } else {
            navigationSuiteState.show()
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            MainScreen.entries.forEach {
                item(
                    icon = { Icon(it.icon(), contentDescription = null) },
                    label = { Text(stringResource(it.title)) },
                    alwaysShowLabel = true,
                    selected = currentRouteRoot != null && currentRouteRoot[0] == it.route,
                    onClick = { mainNavControllerNavigateToRoute(navController, it.route) },
                )
            }
        },
        modifier = modifier,
        navigationSuiteColors = navigationSuiteColors,
        state = navigationSuiteState,
    ) {
        MainNavigationGraph(navController, initialNavigateRoute = initialNavigateRoute)
    }
}
