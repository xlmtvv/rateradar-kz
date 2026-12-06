package kz.edu.kbtu.rateradar.presentation.profile

import kz.edu.kbtu.rateradar.domain.model.ThemeMode

data class ProfileUiState(
    val email: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
