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
                    navController.navigate(Routes.AUTH) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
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

fun NavHostController.navigateToTab(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(Routes.OFFICES) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavBackStackEntry.isResumed(): Boolean = lifecycle.currentState == Lifecycle.State.RESUMED

private fun NavHostController.openOffice(from: NavBackStackEntry, officeId: String) {
    if (from.isResumed()) navigate(Routes.officeDetails(officeId))
}
