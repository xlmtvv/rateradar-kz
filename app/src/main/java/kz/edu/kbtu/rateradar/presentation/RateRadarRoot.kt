package kz.edu.kbtu.rateradar.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.edu.kbtu.rateradar.domain.model.ThemeMode
import kz.edu.kbtu.rateradar.presentation.navigation.AppNavHost
import kz.edu.kbtu.rateradar.presentation.navigation.Routes
import kz.edu.kbtu.rateradar.presentation.navigation.TopLevelDestination
import kz.edu.kbtu.rateradar.presentation.navigation.navigateToTab
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import org.koin.androidx.compose.koinViewModel

/** The root of the UI: applies the chosen theme and shows the screens with the bottom bar. */
@Composable
fun RateRadarRoot(viewModel: MainViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        // Settings are read in a few milliseconds; the window background is already the theme color.
        MainUiState.Loading -> Box(Modifier.fillMaxSize())
        is MainUiState.Ready -> {
            val darkTheme = when (state.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            RateRadarTheme(darkTheme = darkTheme) {
                RateRadarApp(startRoute = if (state.isSignedIn) Routes.OFFICES else Routes.AUTH)
            }
        }
    }
}

@Composable
private fun RateRadarApp(startRoute: String) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppNavigationBar(
                    currentRoute = currentRoute,
                    onTabClick = { destination -> navController.navigateToTab(destination) },
                )
            }
        },
        // Every screen has its own Scaffold that handles the system bars.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            startRoute = startRoute,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun AppNavigationBar(
    currentRoute: String?,
    onTabClick: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = destination.route == currentRoute
            NavigationBarItem(
                selected = selected,
                onClick = { onTabClick(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}
