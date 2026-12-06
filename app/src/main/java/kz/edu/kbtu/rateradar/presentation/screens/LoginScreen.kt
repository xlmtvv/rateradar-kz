package kz.edu.kbtu.rateradar.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.presentation.LoginUiState
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

@Composable
fun LoginScreen(state: LoginUiState, onSubmit: (String, String, Boolean) -> Unit, clearError: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        Text(stringResource(R.string.sign_in), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                clearError()
            },
            label = { Text(stringResource(R.string.login_email)) }, singleLine = true,
            enabled = !state.loading, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                clearError()
            },
            label = { Text(stringResource(R.string.password)) }, singleLine = true,
            enabled = !state.loading, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
        )
        state.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        val enabled = email.isNotBlank() && password.isNotEmpty() && !state.loading
        Button(onClick = { onSubmit(email, password, false) }, enabled = enabled) {
            Text(stringResource(R.string.sign_in))
        }
        OutlinedButton(onClick = { onSubmit(email, password, true) }, enabled = enabled) {
            Text(stringResource(R.string.create_account))
        }
        if (state.loading) CircularProgressIndicator()
    }
}
