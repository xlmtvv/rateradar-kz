package kz.edu.kbtu.rateradar.presentation.auth

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/** Sign in or create an account with email and password. */
@Composable
fun AuthScreen(
    state: AuthUiState,
    onModeChange: (AuthMode) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl, vertical = Spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = Sizes.authFormMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AuthHeader()
                Spacer(Modifier.height(Spacing.xl))
                AuthModeSelector(mode = state.mode, enabled = !state.isLoading, onModeChange = onModeChange)
                Spacer(Modifier.height(Spacing.lg))
                EmailField(state = state, onEmailChange = onEmailChange)
                PasswordField(state = state, onPasswordChange = onPasswordChange, onDone = onSubmit)
                Spacer(Modifier.height(Spacing.xl))
                SubmitButton(state = state, onSubmit = onSubmit)
                state.errorMessage?.let { message ->
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        text = stringResource(message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthHeader() {
    Icon(
        painter = painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(Sizes.authLogo),
    )
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
    )
    Text(
        text = stringResource(R.string.auth_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun AuthModeSelector(
    mode: AuthMode,
    enabled: Boolean,
    onModeChange: (AuthMode) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        AuthMode.entries.forEachIndexed { index, item ->
            SegmentedButton(
                selected = item == mode,
                onClick = { onModeChange(item) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(index = index, count = AuthMode.entries.size),
            ) {
                Text(stringResource(item.labelRes()))
            }
        }
    }
}

@Composable
private fun EmailField(state: AuthUiState, onEmailChange: (String) -> Unit) {
    OutlinedTextField(
        value = state.email,
        onValueChange = onEmailChange,
        label = { Text(stringResource(R.string.email)) },
        isError = state.emailError != null,
        supportingText = state.emailError?.let { error -> { Text(stringResource(error)) } },
        singleLine = true,
        enabled = !state.isLoading,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PasswordField(
    state: AuthUiState,
    onPasswordChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = state.password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(R.string.password)) },
        isError = state.passwordError != null,
        supportingText = state.passwordError?.let { error -> { Text(stringResource(error)) } },
        singleLine = true,
        enabled = !state.isLoading,
        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                Icon(
                    imageVector = if (isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = stringResource(
                        if (isPasswordVisible) R.string.hide_password else R.string.show_password,
                    ),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SubmitButton(state: AuthUiState, onSubmit: () -> Unit) {
    Button(
        onClick = onSubmit,
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.minTouchTarget),
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                color = LocalContentColor.current,
                strokeWidth = Sizes.buttonProgressStroke,
                modifier = Modifier.size(Sizes.buttonProgress),
            )
        } else {
            Text(stringResource(state.mode.labelRes()))
        }
    }
}

@StringRes
private fun AuthMode.labelRes(): Int = when (this) {
    AuthMode.SIGN_IN -> R.string.sign_in
    AuthMode.SIGN_UP -> R.string.create_account
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenPreview() {
    RateRadarTheme(darkTheme = false) {
        AuthScreen(
            state = AuthUiState(email = "student@kbtu.kz"),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AuthScreenErrorDarkPreview() {
    RateRadarTheme(darkTheme = true) {
        AuthScreen(
            state = AuthUiState(
                mode = AuthMode.SIGN_UP,
                email = "student",
                emailError = R.string.error_email_invalid,
                passwordError = R.string.error_password_short,
            ),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenLoadingPreview() {
    RateRadarTheme(darkTheme = false) {
        AuthScreen(
            state = AuthUiState(email = "student@kbtu.kz", password = "secret1", isLoading = true),
            onModeChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
        )
    }
}
