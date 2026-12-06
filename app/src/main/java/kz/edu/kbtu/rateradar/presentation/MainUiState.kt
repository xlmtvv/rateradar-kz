package kz.edu.kbtu.rateradar.presentation

import kz.edu.kbtu.rateradar.domain.model.ThemeMode

sealed interface MainUiState {
    /** Settings are still being read from DataStore. */
    data object Loading : MainUiState

    data class Ready(
        val themeMode: ThemeMode,
        val isSignedIn: Boolean,
    ) : MainUiState
}
