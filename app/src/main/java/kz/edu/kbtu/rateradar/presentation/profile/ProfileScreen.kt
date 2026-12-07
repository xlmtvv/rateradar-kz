package kz.edu.kbtu.rateradar.presentation.profile

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.ThemeMode
import kz.edu.kbtu.rateradar.presentation.common.labelRes
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/** Account email, theme choice, notifications and sign out. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    notificationsAllowed: Boolean,
    notificationsDenied: Boolean,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onAllowNotificationsClick: () -> Unit,
    onSignOutClick: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_profile)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = Sizes.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(vertical = Spacing.lg),
            ) {
                AccountHeader(email = state.email)
                Spacer(Modifier.height(Spacing.xl))
                ThemeSelector(themeMode = state.themeMode, onThemeModeSelected = onThemeModeSelected)
                Spacer(Modifier.height(Spacing.xl))
                NotificationsItem(
                    allowed = notificationsAllowed,
                    denied = notificationsDenied,
                    onAllowClick = onAllowNotificationsClick,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ListItem(
                    headlineContent = { Text(stringResource(R.string.sign_out)) },
                    leadingContent = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null) },
                    modifier = Modifier.clickable(role = Role.Button, onClick = onSignOutClick),
                )
            }
        }
    }
}

@Composable
private fun AccountHeader(email: String) {
    Row(
        modifier = Modifier.padding(horizontal = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(Sizes.avatar),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = email.firstOrNull()?.uppercase().orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        Spacer(Modifier.width(Spacing.lg))
        Column {
            Text(
                text = email,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.signed_in),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ThemeSelector(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.sm))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = mode == themeMode,
                    onClick = { onThemeModeSelected(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeMode.entries.size),
                ) {
                    Text(stringResource(mode.labelRes()))
                }
            }
        }
    }
}

/** Shows "Allow" until the user grants the notification permission, and "Open settings" after a refusal. */
@Composable
private fun NotificationsItem(allowed: Boolean, denied: Boolean, onAllowClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(R.string.notifications)) },
        supportingContent = { Text(stringResource(R.string.notifications_summary)) },
        leadingContent = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
        trailingContent = {
            if (allowed) {
                Text(stringResource(R.string.notifications_on))
            } else {
                TextButton(onClick = onAllowClick) {
                    Text(stringResource(if (denied) R.string.open_settings else R.string.allow))
                }
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    RateRadarTheme(darkTheme = false) {
        ProfileScreen(
            state = ProfileUiState(email = "student@kbtu.kz"),
            notificationsAllowed = false,
            notificationsDenied = false,
            onThemeModeSelected = {},
            onAllowNotificationsClick = {},
            onSignOutClick = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileScreenDarkPreview() {
    RateRadarTheme(darkTheme = true) {
        ProfileScreen(
            state = ProfileUiState(email = "student@kbtu.kz", themeMode = ThemeMode.DARK),
            notificationsAllowed = true,
            notificationsDenied = false,
            onThemeModeSelected = {},
            onAllowNotificationsClick = {},
            onSignOutClick = {},
        )
    }
}
