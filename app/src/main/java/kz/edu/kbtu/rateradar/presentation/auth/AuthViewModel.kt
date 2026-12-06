package kz.edu.kbtu.rateradar.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.AuthResult
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onModeChange(mode: AuthMode) {
        _uiState.update { it.copy(mode = mode, emailError = null, passwordError = null, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, errorMessage = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val email = state.email.trim()
        val emailError = when {
            email.isEmpty() -> R.string.error_email_empty
            !EMAIL_PATTERN.matches(email) -> R.string.error_email_invalid
            else -> null
        }
        val passwordError = when {
            state.password.isEmpty() -> R.string.error_password_empty
            state.mode == AuthMode.SIGN_UP && state.password.length < MIN_PASSWORD_LENGTH -> R.string.error_password_short
            else -> null
        }
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.SIGN_IN -> authRepository.signIn(email, state.password)
                AuthMode.SIGN_UP -> authRepository.signUp(email, state.password)
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSignedIn = result == AuthResult.Success,
                    errorMessage = result.toMessage(),
                )
            }
        }
    }

    private fun AuthResult.toMessage(): Int? = when (this) {
        AuthResult.Success -> null
        AuthResult.WrongCredentials -> R.string.error_wrong_credentials
        AuthResult.EmailAlreadyUsed -> R.string.error_email_in_use
        AuthResult.WeakPassword -> R.string.error_password_short
        AuthResult.NoConnection -> R.string.error_no_connection
        AuthResult.UnknownError -> R.string.error_unknown
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
        val EMAIL_PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
