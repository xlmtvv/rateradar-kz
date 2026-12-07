package kz.edu.kbtu.rateradar.presentation.offices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.domain.model.OfficeFilter
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository
import kz.edu.kbtu.rateradar.domain.repository.LocationRepository
import kz.edu.kbtu.rateradar.domain.repository.OfficeRepository
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository
import kz.edu.kbtu.rateradar.domain.usecase.GetOfficesUseCase
import kz.edu.kbtu.rateradar.domain.usecase.ToggleFavoriteUseCase
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus

class OfficesViewModel(
    private val getOffices: GetOfficesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val officeRepository: OfficeRepository,
    private val settingsRepository: SettingsRepository,
    private val locationRepository: LocationRepository,
    favoriteRepository: FavoriteRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val userLocation = MutableStateFlow<GeoPoint?>(null)
    private val refreshState = MutableStateFlow(RefreshState())
    private val screenMessages = MutableStateFlow(ScreenMessages())
    private var refreshJob: Job? = null

    private val filter = combine(settingsRepository.settings, query, userLocation) { settings, query, location ->
        OfficeFilter(settings.city, settings.currency, settings.sortOrder, query, location)
    }

    /** The filter together with the offices that match it, so the screen never mixes old and new data. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredOffices = filter.flatMapLatest { filter ->
        getOffices(filter).map { offices -> filter to offices }
    }

    private val favoriteIds = favoriteRepository.observeFavorites()
        .map { favorites -> favorites.map { it.officeId }.toSet() }
        .catch { emit(emptySet()) }

    val uiState: StateFlow<OfficesUiState> =
        combine(filteredOffices, favoriteIds, refreshState, screenMessages) { (filter, offices), favoriteIds, refresh, messages ->
            OfficesUiState(
                city = filter.city,
                currency = filter.currency,
                sortOrder = filter.sortOrder,
                offices = offices,
                favoriteIds = favoriteIds,
                status = when {
                    offices.isNotEmpty() -> ScreenStatus.CONTENT
                    filter.query.isNotBlank() -> ScreenStatus.EMPTY
                    refresh.isRefreshing -> ScreenStatus.LOADING
                    refresh.failed -> ScreenStatus.ERROR
                    else -> ScreenStatus.EMPTY
                },
                isRefreshing = refresh.isRefreshing,
                showOfflineMessage = messages.showOfflineMessage && offices.isNotEmpty(),
                showLocationRationale = messages.showLocationRationale,
                message = messages.message,
            )
        }
            .catch { emit(OfficesUiState(status = ScreenStatus.ERROR)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OfficesUiState())

    init {
        refresh()
        viewModelScope.launch {
            if (settingsRepository.settings.first().sortOrder == SortOrder.NEAREST) loadUserLocation()
        }
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshState.value = RefreshState(isRefreshing = true)
        refreshJob = viewModelScope.launch {
            val result = officeRepository.refreshOffices()
            refreshState.value = RefreshState(failed = result.isFailure)
            screenMessages.update { it.copy(showOfflineMessage = result.isFailure) }
        }
    }

    fun onQueryChange(text: String) {
        query.value = text
    }

    fun onCitySelected(city: City) {
        viewModelScope.launch { settingsRepository.setCity(city) }
    }

    fun onCurrencySelected(currency: Currency) {
        viewModelScope.launch { settingsRepository.setCurrency(currency) }
    }

    /** For [SortOrder.NEAREST] the screen asks for the location permission before calling this. */
    fun onSortOrderSelected(sortOrder: SortOrder) {
        viewModelScope.launch { settingsRepository.setSortOrder(sortOrder) }
        if (sortOrder == SortOrder.NEAREST) {
            loadUserLocation()
        } else {
            // The location card is only about "Nearest".
            screenMessages.update { it.copy(showLocationRationale = false) }
        }
    }

    fun onLocationPermissionDenied() {
        screenMessages.update { it.copy(showLocationRationale = true) }
    }

    fun onLocationRationaleDismissed() {
        screenMessages.update { it.copy(showLocationRationale = false) }
    }

    fun onFavoriteClick(office: Office) {
        val isFavorite = office.id in uiState.value.favoriteIds
        viewModelScope.launch {
            toggleFavorite(office, isFavorite).onFailure {
                screenMessages.update { it.copy(message = R.string.favorite_error) }
            }
        }
    }

    fun onOfflineMessageShown() {
        screenMessages.update { it.copy(showOfflineMessage = false) }
    }

    fun onMessageShown() {
        screenMessages.update { it.copy(message = null) }
    }

    private fun loadUserLocation() {
        screenMessages.update { it.copy(showLocationRationale = false) }
        viewModelScope.launch {
            val location = locationRepository.getCurrentLocation()
            userLocation.value = location
            screenMessages.update { it.copy(showLocationRationale = location == null) }
        }
    }

    private data class RefreshState(
        val isRefreshing: Boolean = false,
        val failed: Boolean = false,
    )

    private data class ScreenMessages(
        val showOfflineMessage: Boolean = false,
        val showLocationRationale: Boolean = false,
        val message: Int? = null,
    )
}
