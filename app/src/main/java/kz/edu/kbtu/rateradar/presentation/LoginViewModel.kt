package kz.edu.kbtu.rateradar.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository
import kz.edu.kbtu.rateradar.domain.repository.PushTokenRepository

data class LoginUiState(
    val uid: String? = null,
    val email: String = "",
    val loading: Boolean = false,
    val error: Int? = null,
    val askNotifications: Boolean = false,
)

class LoginViewModel(
    private val auth: AuthRepository,
    private val tokens: PushTokenRepository,
) : ViewModel() {
    private val state = MutableStateFlow(LoginUiState(auth.currentUserId, auth.currentEmail.orEmpty()))
    val uiState = state.asStateFlow()
    private var tokenJob: Job? = null

    init {
        auth.currentUserId?.let { syncToken(it) }
    }

    fun submit(email: String, password: String, create: Boolean) {
        if (state.value.loading) return
        state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                if (create) auth.signUp(email.trim(), password) else auth.signIn(email.trim(), password)
                val uid = checkNotNull(auth.currentUserId)
                state.value = LoginUiState(uid, auth.currentEmail.orEmpty(), askNotifications = true)
                syncToken(uid)
            } catch (e: FirebaseException) {
                val message = when (e) {
                    is FirebaseAuthWeakPasswordException -> R.string.password_hint
                    is FirebaseAuthUserCollisionException -> R.string.email_in_use
                    is FirebaseAuthInvalidCredentialsException -> {
                        if (e.errorCode == "ERROR_INVALID_EMAIL") R.string.invalid_email else R.string.sign_in_failed
                    }
                    is FirebaseAuthInvalidUserException -> R.string.sign_in_failed
                    is FirebaseNetworkException -> R.string.error_network
                    else -> if (create) R.string.sign_up_failed else R.string.sign_in_failed
                }
                state.update { it.copy(loading = false, error = message) }
            }
        }
    }

    private fun syncToken(uid: String) {
        tokenJob = viewModelScope.launch {
            try {
                tokens.sync(uid)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("RateRadarPush", "Could not save the notification token", e)
            }
        }
    }

    fun permissionRequested() {
        state.update { it.copy(askNotifications = false) }
    }

    fun clearError() {
        state.update { it.copy(error = null) }
    }

    fun signOut() {
        tokenJob?.cancel()
        auth.signOut()
        state.value = LoginUiState()
    }
}
