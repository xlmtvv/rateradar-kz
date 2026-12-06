package kz.edu.kbtu.rateradar.presentation

import kz.edu.kbtu.rateradar.MainDispatcherRule
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.AuthResult
import kz.edu.kbtu.rateradar.fake.FakeAuthRepository
import kz.edu.kbtu.rateradar.presentation.auth.AuthMode
import kz.edu.kbtu.rateradar.presentation.auth.AuthViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAuthRepository()
    // Created on first use, after MainDispatcherRule has replaced Dispatchers.Main.
    private val viewModel by lazy { AuthViewModel(repository) }

    @Test
    fun invalidFormShowsErrorsUnderFieldsWithoutCallingFirebase() {
        viewModel.onModeChange(AuthMode.SIGN_UP)
        viewModel.onEmailChange("student.kbtu.kz")
        viewModel.onPasswordChange("123")

        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals(R.string.error_email_invalid, state.emailError)
        assertEquals(R.string.error_password_short, state.passwordError)
        assertEquals(0, repository.signInCalls)
    }

    @Test
    fun correctPasswordSignsIn() {
        viewModel.onEmailChange("student@kbtu.kz")
        viewModel.onPasswordChange("secret1")

        viewModel.onSubmit()

        assertTrue(viewModel.uiState.value.isSignedIn)
    }

    @Test
    fun wrongPasswordShowsMessage() {
        repository.result = AuthResult.WrongCredentials
        viewModel.onEmailChange("student@kbtu.kz")
        viewModel.onPasswordChange("wrong-password")

        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertFalse(state.isSignedIn)
        assertEquals(R.string.error_wrong_credentials, state.errorMessage)
    }
}
