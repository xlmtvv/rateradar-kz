package kz.edu.kbtu.rateradar.presentation.details

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.presentation.common.SnackbarMessageEffect
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Connects the details screen to its ViewModel and opens the dialer and maps apps. */
@Composable
fun OfficeDetailsRoute(
    officeId: String,
    onBack: () -> Unit,
    viewModel: OfficeDetailsViewModel = koinViewModel { parametersOf(officeId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noAppMessage = stringResource(R.string.no_app_found)

    // Shows a Snackbar when the phone has no app for the action (for example, no maps app).
    fun open(intent: Intent) {
        if (!context.tryStartActivity(intent)) {
            scope.launch { snackbarHostState.showSnackbar(noAppMessage) }
        }
    }

    val message = (state as? OfficeDetailsUiState.Content)?.message
    SnackbarMessageEffect(message, snackbarHostState, viewModel::onMessageShown)

    OfficeDetailsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onFavoriteClick = viewModel::onFavoriteClick,
        onCallClick = { phone -> open(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())) },
        onOpenMapClick = { office -> open(Intent(Intent.ACTION_VIEW, office.mapUri())) },
    )
}

/** "geo:43.22,76.9?q=43.22,76.9(Name)" puts a pin with the office name in any maps app. */
private fun Office.mapUri(): Uri {
    val coordinates = "${location.latitude},${location.longitude}"
    return "geo:$coordinates?q=$coordinates(${Uri.encode(name)})".toUri()
}

private fun Context.tryStartActivity(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
