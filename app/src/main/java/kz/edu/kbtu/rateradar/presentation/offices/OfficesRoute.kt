package kz.edu.kbtu.rateradar.presentation.offices

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.presentation.common.SnackbarMessageEffect
import org.koin.androidx.compose.koinViewModel

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_COARSE_LOCATION,
    Manifest.permission.ACCESS_FINE_LOCATION,
)

/** Connects the Offices screen to its ViewModel and handles permissions and Snackbars. */
@Composable
fun OfficesRoute(
    onOfficeClick: (String) -> Unit,
    viewModel: OfficesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The search text belongs to the screen; the ViewModel only receives it.
    var query by rememberSaveable { mutableStateOf("") }
    // If Android closed the app in the background, the text comes back from rememberSaveable,
    // but the ViewModel is new and empty, so it gets the restored text again.
    LaunchedEffect(Unit) { viewModel.onQueryChange(query) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Back from the location settings: if the explanation is still shown, try to get the location again.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (state.showLocationRationale && context.hasLocationPermission()) {
            viewModel.onSortOrderSelected(SortOrder.NEAREST)
        }
    }

    // The user may allow only the approximate location, which is enough for "Nearest".
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        if (results.values.any { it }) {
            viewModel.onSortOrderSelected(SortOrder.NEAREST)
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    OfflineSnackbarEffect(
        show = state.showOfflineMessage,
        snackbarHostState = snackbarHostState,
        onShown = viewModel::onOfflineMessageShown,
        onRetry = viewModel::refresh,
    )
    SnackbarMessageEffect(state.message, snackbarHostState, viewModel::onMessageShown)

    OfficesScreen(
        state = state,
        query = query,
        snackbarHostState = snackbarHostState,
        onQueryChange = { text ->
            query = text
            viewModel.onQueryChange(text)
        },
        onCitySelected = viewModel::onCitySelected,
        onCurrencySelected = viewModel::onCurrencySelected,
        onSortOrderSelected = { sortOrder ->
            if (sortOrder == SortOrder.NEAREST && !context.hasLocationPermission()) {
                locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
            } else {
                viewModel.onSortOrderSelected(sortOrder)
            }
        },
        onRefresh = viewModel::refresh,
        onOfficeClick = onOfficeClick,
        onFavoriteClick = viewModel::onFavoriteClick,
        onAllowLocationClick = {
            // The permission can be granted while the location itself is turned off on the phone.
            if (context.hasLocationPermission()) {
                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            } else {
                locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
            }
        },
        onOpenSettingsClick = { context.startActivity(appSettingsIntent(context)) },
        onLocationRationaleDismiss = viewModel::onLocationRationaleDismissed,
    )
}

/** "Showing saved rates, no connection" with a Retry action. */
@Composable
private fun OfflineSnackbarEffect(
    show: Boolean,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit,
    onRetry: () -> Unit,
) {
    val message = stringResource(R.string.offline_message)
    val retryLabel = stringResource(R.string.retry)
    LaunchedEffect(show) {
        if (show) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = retryLabel,
                duration = SnackbarDuration.Long,
            )
            onShown()
            if (result == SnackbarResult.ActionPerformed) onRetry()
        }
    }
}

private fun Context.hasLocationPermission(): Boolean =
    LOCATION_PERMISSIONS.any { permission ->
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

/** Opens this app's page in the system settings, where the user can allow the location. */
private fun appSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
