package kz.edu.kbtu.rateradar.presentation.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    var currentEmail by remember { mutableStateOf(auth.currentUser?.email) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { currentEmail = it.currentUser?.email }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.large),
        ) {
            val email = currentEmail
            if (email == null) {
                AccountForm(auth)
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.extraLarge),
                        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(36.dp))
                        Text(stringResource(R.string.signed_in), style = MaterialTheme.typography.labelLarge)
                        Text(email, style = MaterialTheme.typography.titleLarge)
                    }
                }
                OutlinedButton(onClick = { auth.signOut() }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.sign_out))
                }
            }
        }
    }
}

@Composable
private fun AccountForm(auth: FirebaseAuth) {
    var registering by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        Text(
            text = stringResource(if (registering) R.string.sign_up else R.string.sign_in),
            style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                error = null
            },
            label = { Text(stringResource(R.string.university_email)) },
            enabled = !sending,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                error = null
            },
            label = { Text(stringResource(R.string.password)) },
            supportingText = if (registering) {
                { Text(stringResource(R.string.password_hint)) }
            } else null,
            enabled = !sending,
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )
        error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !sending && email.isNotBlank() && password.isNotEmpty() && (!registering || password.length >= 6),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val address = email.trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
                    error = R.string.invalid_email
                } else {
                    sending = true
                    error = null
                    val request = if (registering) {
                        auth.createUserWithEmailAndPassword(address, password)
                    } else {
                        auth.signInWithEmailAndPassword(address, password)
                    }
                    request.addOnCompleteListener { task ->
                        sending = false
                        if (!task.isSuccessful) {
                            error = when (task.exception) {
                                is FirebaseNetworkException -> R.string.error_network
                                is FirebaseAuthUserCollisionException -> R.string.email_in_use
                                else -> if (registering) R.string.sign_up_failed else R.string.sign_in_failed
                            }
                        }
                    }
                }
            },
        ) { Text(stringResource(if (registering) R.string.create_account else R.string.sign_in)) }
        TextButton(
            enabled = !sending,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = {
                registering = !registering
                password = ""
                error = null
            },
        ) { Text(stringResource(if (registering) R.string.switch_to_sign_in else R.string.switch_to_sign_up)) }
    }
}
