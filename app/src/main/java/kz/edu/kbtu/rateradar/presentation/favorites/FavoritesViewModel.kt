package kz.edu.kbtu.rateradar.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository
import kz.edu.kbtu.rateradar.domain.usecase.UpdateFavoriteNoteUseCase
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus

class FavoritesViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val updateFavoriteNote: UpdateFavoriteNoteUseCase,
) : ViewModel() {

    private val retryCount = MutableStateFlow(0)
    private val removedFavorite = MutableStateFlow<Favorite?>(null)
    private val message = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val favoritesState = retryCount.flatMapLatest {
        favoriteRepository.observeFavorites()
            .map { favorites ->
                FavoritesUiState(
                    status = if (favorites.isEmpty()) ScreenStatus.EMPTY else ScreenStatus.CONTENT,
                    favorites = favorites,
                )
            }
            .onStart { emit(FavoritesUiState(status = ScreenStatus.LOADING)) }
            .catch { emit(FavoritesUiState(status = ScreenStatus.ERROR)) }
    }

    val uiState: StateFlow<FavoritesUiState> =
        combine(favoritesState, removedFavorite, message) { state, removed, message ->
            state.copy(removedFavorite = removed, message = message)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun onRetry() {
        retryCount.update { it + 1 }
    }

    fun onRemove(favorite: Favorite) {
        viewModelScope.launch {
            favoriteRepository.removeFavorite(favorite.officeId)
                .onSuccess { removedFavorite.value = favorite }
                .onFailure { message.value = R.string.favorite_error }
        }
    }

    fun onUndoRemove() {
        val favorite = removedFavorite.value ?: return
        removedFavorite.value = null
        viewModelScope.launch {
            favoriteRepository.addFavorite(favorite)
                .onFailure { message.value = R.string.favorite_error }
        }
    }

    fun onRemoveMessageShown() {
        removedFavorite.value = null
    }

    fun onSaveNote(officeId: String, note: String) {
        viewModelScope.launch {
            message.value = if (updateFavoriteNote(officeId, note).isSuccess) R.string.note_saved else R.string.note_error
        }
    }

    fun onMessageShown() {
        message.value = null
    }
}
