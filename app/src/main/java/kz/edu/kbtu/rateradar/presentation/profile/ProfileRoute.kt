package kz.edu.kbtu.rateradar.presentation.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

/** Connects the Profile screen to its ViewModel and asks for the notification permission. */
@Composable
fun ProfileRoute(
    onSignedOut: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notificationsAllowed by remember { mutableStateOf(context.areNotificationsAllowed()) }
    // After a refusal Android may not show the dialog again, so the button opens the system settings instead.
    var notificationsDenied by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsAllowed = granted
        notificationsDenied = !granted
    }
    // Back from the system settings: the user may have turned notifications on or off there.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsAllowed = context.areNotificationsAllowed()
    }

    ProfileScreen(
        state = state,
        notificationsAllowed = notificationsAllowed,
        notificationsDenied = notificationsDenied,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onAllowNotificationsClick = {
            if (notificationsDenied || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                context.startActivity(notificationSettingsIntent(context))
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onSignOutClick = {
            viewModel.onSignOut()
            onSignedOut()
        },
    )
}

/** Before Android 13 notifications do not need a runtime permission. */
private fun Context.areNotificationsAllowed(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

/** This app's notification page in the system settings. */
private fun notificationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
