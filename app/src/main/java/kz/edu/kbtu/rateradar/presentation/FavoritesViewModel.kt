package kz.edu.kbtu.rateradar.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.domain.model.ExchangeOffice
import kz.edu.kbtu.rateradar.domain.model.FavoriteOffice
import kz.edu.kbtu.rateradar.domain.repository.AnalyticsRepository
import kz.edu.kbtu.rateradar.domain.repository.FavoritesRepository

data class FavoritesUiState(
    val items: List<FavoriteOffice> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false,
)

class FavoritesViewModel(
    private val uid: String,
    private val repository: FavoritesRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {
    private val attempts = MutableStateFlow(0)
    private val writeFailed = MutableStateFlow(false)
    val writeError = writeFailed.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState = attempts.flatMapLatest {
        repository.observe(uid)
            .map { FavoritesUiState(items = it, loading = false) }
            .onStart { emit(FavoritesUiState()) }
            .catch { emit(FavoritesUiState(loading = false, failed = true)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun retry() = attempts.update { it + 1 }

    fun toggle(office: ExchangeOffice) {
        val current = uiState.value
        if (current.loading || current.failed) return
        val id = office.id.toString()
        if (current.items.any { it.id == id }) remove(id) else add(office)
    }

    private fun add(office: ExchangeOffice) = write {
        repository.add(uid, office)
        analytics.favoriteAdded(office.city)
    }

    fun pin(item: FavoriteOffice) = write {
        repository.setPinned(uid, item.id, !item.pinned)
        analytics.favoritePinned(!item.pinned)
    }

    fun remove(id: String) = write { repository.remove(uid, id) }

    fun dismissError() { writeFailed.value = false }

    private fun write(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                writeFailed.value = true
            }
        }
    }
}
