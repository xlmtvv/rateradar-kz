package kz.edu.kbtu.rateradar.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import kz.edu.kbtu.rateradar.presentation.auth.AuthRoute
import kz.edu.kbtu.rateradar.presentation.details.OfficeDetailsRoute
import kz.edu.kbtu.rateradar.presentation.favorites.FavoritesRoute
import kz.edu.kbtu.rateradar.presentation.offices.OfficesRoute
import kz.edu.kbtu.rateradar.presentation.profile.ProfileRoute

@Composable
fun AppNavHost(
    navController: NavHostController,
    startRoute: String,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startRoute,
        modifier = modifier,
    ) {
        composable(Routes.AUTH) {
            AuthRoute(
                onSignedIn = {
                    // Remove the sign-in screen, so Back does not return to it.
                    navController.navigate(Routes.OFFICES) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.OFFICES) { entry ->
            OfficesRoute(onOfficeClick = { officeId -> navController.openOffice(from = entry, officeId) })
        }
        composable(Routes.FAVORITES) { entry ->
            FavoritesRoute(onFavoriteClick = { officeId -> navController.openOffice(from = entry, officeId) })
        }
        composable(Routes.PROFILE) {
            ProfileRoute(
                onSignedOut = {
                    // Clear the whole back stack and start again from the sign-in screen.
                    navController.navigate(Routes.AUTH) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                    // Forget the saved tabs, so the next account does not see this account's screens.
                    navController.clearBackStack(Routes.FAVORITES)
                    navController.clearBackStack(Routes.PROFILE)
                },
            )
        }
        composable(
            route = Routes.OFFICE_DETAILS,
            arguments = listOf(navArgument(Routes.OFFICE_ID) { type = NavType.StringType }),
        ) { backStackEntry ->
            OfficeDetailsRoute(
                officeId = backStackEntry.arguments?.getString(Routes.OFFICE_ID).orEmpty(),
                onBack = { if (backStackEntry.isResumed()) navController.popBackStack() },
            )
        }
    }
}

/** Opens a bottom-bar tab. Each tab keeps its own state, and tapping a tab twice does nothing. */
fun NavHostController.navigateToTab(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(Routes.OFFICES) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * A screen that is already leaving is no longer RESUMED, so its clicks are ignored.
 * Without this check a quick double tap on Back pops two screens and leaves an empty screen.
 */
private fun NavBackStackEntry.isResumed(): Boolean = lifecycle.currentState == Lifecycle.State.RESUMED

private fun NavHostController.openOffice(from: NavBackStackEntry, officeId: String) {
    if (from.isResumed()) navigate(Routes.officeDetails(officeId))
}
