package kz.edu.kbtu.rateradar.presentation.favorites

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.presentation.common.SnackbarMessageEffect
import org.koin.androidx.compose.koinViewModel

/** Connects the Favorites screen to its ViewModel and shows the Undo Snackbar. */
@Composable
fun FavoritesRoute(
    onFavoriteClick: (String) -> Unit,
    viewModel: FavoritesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val removedMessage = stringResource(R.string.favorite_removed)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(state.removedFavorite) {
        if (state.removedFavorite != null) {
            // With an action the Snackbar would stay until tapped, so it hides after about 10 seconds.
            val result = snackbarHostState.showSnackbar(
                message = removedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.onUndoRemove()
            } else {
                viewModel.onRemoveMessageShown()
            }
        }
    }
    SnackbarMessageEffect(state.message, snackbarHostState, viewModel::onMessageShown)

    FavoritesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onFavoriteClick = onFavoriteClick,
        onSaveNote = viewModel::onSaveNote,
        onRemove = viewModel::onRemove,
        onRetry = viewModel::onRetry,
    )
}
