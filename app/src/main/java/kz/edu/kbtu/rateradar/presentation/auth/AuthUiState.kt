package kz.edu.kbtu.rateradar.presentation.auth

import androidx.annotation.StringRes

enum class AuthMode {
    SIGN_IN, SIGN_UP
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val errorMessage: Int? = null,
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
)
