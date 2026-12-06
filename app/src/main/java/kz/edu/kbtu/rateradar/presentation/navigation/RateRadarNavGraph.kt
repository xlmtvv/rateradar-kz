package kz.edu.kbtu.rateradar.presentation.navigation

import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.repository.AnalyticsRepository
import kz.edu.kbtu.rateradar.presentation.FavoritesViewModel
import kz.edu.kbtu.rateradar.presentation.LoginViewModel
import kz.edu.kbtu.rateradar.presentation.RateRadarViewModel
import kz.edu.kbtu.rateradar.presentation.screens.*
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

object Routes {
    const val OFFICES = "offices"
    const val DETAILS = "details/{officeId}"
    const val PROFILE = "profile"
    const val FAVORITES = "favorites"
    fun details(officeId: Int) = "details/$officeId"
}

@Composable
fun RateRadarNavGraph() {
    val login: LoginViewModel = koinViewModel()
    val state by login.uiState.collectAsStateWithLifecycle()
    val uid = state.uid
    if (uid == null) {
        TrackScreen("login")
        LoginScreen(state, login::submit, login::clearError)
        return
    }

    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(state.askNotifications) {
        if (state.askNotifications) {
            login.permissionRequested()
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    // This entry owns both ViewModels for the lifetime of the signed-in session.
    key(uid) {
        val session = rememberNavController()
        NavHost(session, startDestination = "signed_in") {
            composable("signed_in") { OfficeNavigation(uid, state.email, login::signOut) }
        }
    }
}

@Composable
private fun OfficeNavigation(uid: String, email: String, onSignOut: () -> Unit) {
    val nav = rememberNavController()
    val offices: RateRadarViewModel = koinViewModel()
    val favorites: FavoritesViewModel = koinViewModel { parametersOf(uid) }
    val state by favorites.uiState.collectAsStateWithLifecycle()
    val writeError by favorites.writeError.collectAsStateWithLifecycle()
    val ids = state.items.mapNotNull { it.id.toIntOrNull() }.toSet()
    val favoritesReady = !state.loading && !state.failed
    NavHost(nav, startDestination = Routes.OFFICES) {
        composable(Routes.OFFICES) {
            TrackScreen("offices")
            ExchangeOfficeListRoute(
                viewModel = offices,
                onOfficeClick = { nav.navigate(Routes.details(it)) },
                onOpenFavorites = { nav.navigate(Routes.FAVORITES) },
                onOpenProfile = { nav.navigate(Routes.PROFILE) },
                favoriteIds = ids,
                favoritesReady = favoritesReady,
                onToggle = favorites::toggle,
            )
        }
        composable(Routes.DETAILS, arguments = listOf(navArgument("officeId") { type = NavType.IntType })) { entry ->
            TrackScreen("office_details")
            OfficeDetailsRoute(
                officeId = entry.arguments?.getInt("officeId") ?: return@composable,
                viewModel = offices,
                favoriteIds = ids,
                favoritesReady = favoritesReady,
                onToggle = favorites::toggle,
                onBackClick = { nav.popBackStack() },
            )
        }
        composable(Routes.FAVORITES) {
            TrackScreen("favorites")
            FavoritesScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onOfficeClick = { nav.navigate(Routes.details(it)) },
                onPin = favorites::pin,
                onRemove = favorites::remove,
                onRetry = favorites::retry,
            )
        }
        composable(Routes.PROFILE) {
            TrackScreen("profile")
            ProfileScreen(email, onSignOut) { nav.popBackStack() }
        }
    }
    if (writeError) {
        AlertDialog(onDismissRequest = favorites::dismissError,
            text = { Text(stringResource(R.string.favorite_write_error)) },
            confirmButton = { TextButton(onClick = favorites::dismissError) { Text(stringResource(android.R.string.ok)) } })
    }
}

@Composable
private fun TrackScreen(name: String) {
    val analytics: AnalyticsRepository = koinInject()
    LaunchedEffect(name) { analytics.screen(name) }
}
