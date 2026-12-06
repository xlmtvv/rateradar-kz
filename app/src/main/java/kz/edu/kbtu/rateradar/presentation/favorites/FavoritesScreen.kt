package kz.edu.kbtu.rateradar.presentation.favorites

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.presentation.common.PreviewData
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus
import kz.edu.kbtu.rateradar.presentation.components.EmptyState
import kz.edu.kbtu.rateradar.presentation.components.ErrorState
import kz.edu.kbtu.rateradar.presentation.components.LoadingState
import kz.edu.kbtu.rateradar.presentation.components.NoteDialog
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/** Saved offices with personal notes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    snackbarHostState: SnackbarHostState,
    onFavoriteClick: (String) -> Unit,
    onSaveNote: (officeId: String, note: String) -> Unit,
    onRemove: (Favorite) -> Unit,
    onRetry: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    // The open dialog and its text survive rotation.
    var editingOfficeId by rememberSaveable { mutableStateOf<String?>(null) }
    var noteText by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_favorites)) },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val messageModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())

        Crossfade(targetState = state.status, label = "favorites status") { status ->
            when (status) {
                ScreenStatus.LOADING -> LoadingState(Modifier.padding(innerPadding))
                ScreenStatus.ERROR -> ErrorState(
                    title = stringResource(R.string.favorites_error_title),
                    onRetry = onRetry,
                    modifier = messageModifier,
                )
                ScreenStatus.EMPTY -> EmptyState(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = stringResource(R.string.favorites_empty_title),
                    text = stringResource(R.string.favorites_empty_text),
                    modifier = messageModifier,
                )
                ScreenStatus.CONTENT -> FavoritesList(
                    favorites = state.favorites,
                    contentPadding = innerPadding,
                    onFavoriteClick = onFavoriteClick,
                    onEditNoteClick = { favorite ->
                        noteText = favorite.note
                        editingOfficeId = favorite.officeId
                    },
                    onRemove = onRemove,
                )
            }
        }
    }

    // If the favorite was removed while the dialog was open, the dialog closes.
    val editingFavorite = state.favorites.find { it.officeId == editingOfficeId }
    if (editingFavorite != null) {
        NoteDialog(
            officeName = editingFavorite.name,
            note = noteText,
            onNoteChange = { noteText = it },
            onSave = {
                onSaveNote(editingFavorite.officeId, noteText)
                editingOfficeId = null
            },
            onDismiss = { editingOfficeId = null },
        )
    }
}

@Composable
private fun FavoritesList(
    favorites: List<Favorite>,
    contentPadding: PaddingValues,
    onFavoriteClick: (String) -> Unit,
    onEditNoteClick: (Favorite) -> Unit,
    onRemove: (Favorite) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(vertical = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(favorites, key = { it.officeId }) { favorite ->
            FavoriteCard(
                favorite = favorite,
                onClick = { onFavoriteClick(favorite.officeId) },
                onEditNoteClick = { onEditNoteClick(favorite) },
                onRemoveClick = { onRemove(favorite) },
                modifier = Modifier
                    .animateItem()
                    .widthIn(max = Sizes.contentMaxWidth)
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            )
        }
    }
}

@Composable
private fun FavoritesScreenPreview(state: FavoritesUiState) {
    FavoritesScreen(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onFavoriteClick = {},
        onSaveNote = { _, _ -> },
        onRemove = {},
        onRetry = {},
    )
}

private val contentState = FavoritesUiState(status = ScreenStatus.CONTENT, favorites = PreviewData.favorites)

@Preview(showBackground = true)
@Composable
private fun FavoritesContentPreview() {
    RateRadarTheme(darkTheme = false) { FavoritesScreenPreview(contentState) }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FavoritesContentDarkPreview() {
    RateRadarTheme(darkTheme = true) { FavoritesScreenPreview(contentState) }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesLoadingPreview() {
    RateRadarTheme(darkTheme = false) { FavoritesScreenPreview(FavoritesUiState(status = ScreenStatus.LOADING)) }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesEmptyPreview() {
    RateRadarTheme(darkTheme = false) { FavoritesScreenPreview(FavoritesUiState(status = ScreenStatus.EMPTY)) }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesErrorPreview() {
    RateRadarTheme(darkTheme = false) { FavoritesScreenPreview(FavoritesUiState(status = ScreenStatus.ERROR)) }
}
