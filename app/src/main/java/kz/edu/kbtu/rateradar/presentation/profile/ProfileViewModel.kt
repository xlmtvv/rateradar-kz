package kz.edu.kbtu.rateradar.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.domain.model.ThemeMode
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val email = authRepository.currentUserEmail.orEmpty()

    val uiState: StateFlow<ProfileUiState> = settingsRepository.settings
        .map { settings -> ProfileUiState(email = email, themeMode = settings.themeMode) }
        .catch { emit(ProfileUiState(email = email)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState(email = email))

    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(themeMode) }
    }

    fun onSignOut() {
        authRepository.signOut()
    }
}
