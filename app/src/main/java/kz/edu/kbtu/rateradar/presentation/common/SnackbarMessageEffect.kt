package kz.edu.kbtu.rateradar.presentation.common

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Shows [message] in a Snackbar once, then calls [onMessageShown]
 * so the ViewModel clears it and it is not shown again after rotation.
 */
@Composable
fun SnackbarMessageEffect(
    @StringRes message: Int?,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(context.getString(message))
            onMessageShown()
        }
    }
}
