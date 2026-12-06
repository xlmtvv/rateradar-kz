package kz.edu.kbtu.rateradar.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository
import kz.edu.kbtu.rateradar.domain.repository.OfficeRepository
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository
import kz.edu.kbtu.rateradar.domain.usecase.ToggleFavoriteUseCase

class OfficeDetailsViewModel(
    private val officeId: String,
    private val officeRepository: OfficeRepository,
    private val toggleFavorite: ToggleFavoriteUseCase,
    favoriteRepository: FavoriteRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val loadState = MutableStateFlow(LoadState(isLoading = true))
    private var loadJob: Job? = null
    private val message = MutableStateFlow<Int?>(null)

    private val favorite = favoriteRepository.observeFavorite(officeId)
        .catch { emit(null) }

    val uiState: StateFlow<OfficeDetailsUiState> = combine(
        officeRepository.observeOffice(officeId),
        favorite,
        settingsRepository.settings,
        loadState,
        message,
    ) { office, favorite, settings, load, message ->
        when {
            office != null -> OfficeDetailsUiState.Content(
                office = office,
                selectedCurrency = settings.currency,
                isFavorite = favorite != null,
                note = favorite?.note.orEmpty(),
                message = message,
            )
            load.isLoading -> OfficeDetailsUiState.Loading
            load.failed -> OfficeDetailsUiState.Error
            else -> OfficeDetailsUiState.NotFound
        }
    }
        .catch { emit(OfficeDetailsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OfficeDetailsUiState.Loading)

    init {
        // Normally the Offices screen has already saved the office. If not, download it.
        loadJob = viewModelScope.launch {
            val isSaved = officeRepository.observeOffice(officeId).first() != null
            loadState.value = if (isSaved) LoadState() else download()
        }
    }

    fun onRetry() {
        if (loadJob?.isActive == true) return
        loadState.value = LoadState(isLoading = true)
        loadJob = viewModelScope.launch { loadState.value = download() }
    }

    fun onFavoriteClick() {
        val content = uiState.value as? OfficeDetailsUiState.Content ?: return
        viewModelScope.launch {
            val result = toggleFavorite(content.office, content.isFavorite)
            message.value = when {
                result.isFailure -> R.string.favorite_error
                content.isFavorite -> R.string.favorite_removed
                else -> R.string.favorite_added
            }
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    private suspend fun download(): LoadState {
        val result = officeRepository.refreshOffices()
        return LoadState(failed = result.isFailure)
    }

    private data class LoadState(
        val isLoading: Boolean = false,
        val failed: Boolean = false,
    )
}
