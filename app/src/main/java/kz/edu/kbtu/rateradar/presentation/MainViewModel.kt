package kz.edu.kbtu.rateradar.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kz.edu.kbtu.rateradar.domain.model.ThemeMode
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository

/** State of the whole app: the theme and whether to start on the sign-in screen. */
class MainViewModel(
    settingsRepository: SettingsRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    // Read once: the first screen is chosen only when the app starts.
    private val isSignedIn = authRepository.isSignedIn

    val uiState: StateFlow<MainUiState> = settingsRepository.settings
        .map { settings -> MainUiState.Ready(settings.themeMode, isSignedIn) }
        .catch { emit(MainUiState.Ready(ThemeMode.SYSTEM, isSignedIn)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)
}
