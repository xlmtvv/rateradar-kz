package kz.edu.kbtu.rateradar.presentation.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.presentation.RateRadarUiState
import kz.edu.kbtu.rateradar.presentation.RateReminderStatus
import kz.edu.kbtu.rateradar.presentation.preview.PreviewData
import kz.edu.kbtu.rateradar.presentation.components.LoadingState
import kz.edu.kbtu.rateradar.presentation.components.LoadErrorState
import kz.edu.kbtu.rateradar.presentation.components.EmptyState
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeDetailsScreen(
    uiState: RateRadarUiState,
    onBackClick: () -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onRateReminderClick: () -> Unit = {},
    showNotificationError: Boolean = false,
    onCancelRateReminder: () -> Unit = {},
    favoritesReady: Boolean = true,
) {
    val office = uiState.selectedOffice
    val isFavorite = office != null && office.id in uiState.favoriteIds

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_details)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingState(Modifier.padding(innerPadding))
            uiState.error != null -> LoadErrorState(
                error = uiState.error,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
                httpErrorCode = uiState.httpErrorCode,
            )
            office == null -> {
                EmptyState(
                    icon = Icons.Outlined.Info,
                    title = stringResource(R.string.office_not_found_title),
                    message = stringResource(R.string.office_not_found_message),
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(Spacing.large),
                    verticalArrangement = Arrangement.spacedBy(Spacing.large),
                ) {
                    Image(
                        painter = painterResource(R.drawable.exchange_placeholder),
                        contentDescription = stringResource(R.string.office_image_description, office.name),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Sizes.detailsImageHeight)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop,
                    )

                    Text(
                        text = office.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.large),
                            verticalArrangement = Arrangement.spacedBy(Spacing.small),
                        ) {
                            Text(
                                text = stringResource(R.string.label_city, office.city),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.label_address, office.address),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.label_hours, office.workingHours),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(Spacing.large),
                            verticalArrangement = Arrangement.spacedBy(Spacing.small),
                        ) {
                            Text(
                                text = stringResource(R.string.reference_rate_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            uiState.exchangeRates.forEach { rate ->
                                Text(
                                    text = stringResource(R.string.reference_rate_value, rate.base, rate.rate, rate.quote),
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                Text(
                                    text = stringResource(R.string.reference_rate_date, rate.date),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Text(
                                text = stringResource(R.string.reference_rate_source),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            val reminderButton = if (uiState.rateReminderStatus == RateReminderStatus.ERROR) {
                                R.string.retry
                            } else {
                                R.string.rate_reminder_start
                            }
                            OutlinedButton(
                                onClick = onRateReminderClick,
                                enabled = !uiState.isRateReminderRunning,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(reminderButton))
                            }
                            if (uiState.isRateReminderRunning) {
                                val statusText = if (uiState.rateReminderStatus == RateReminderStatus.LOADING) {
                                    R.string.rate_reminder_loading
                                } else {
                                    R.string.rate_reminder_scheduled
                                }
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                Text(stringResource(statusText), style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = onCancelRateReminder) {
                                    Text(stringResource(R.string.rate_reminder_cancel))
                                }
                            }
                            if (uiState.rateReminderStatus == RateReminderStatus.ERROR) {
                                Text(
                                    text = stringResource(R.string.rate_reminder_error),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                            if (showNotificationError) {
                                Text(
                                    text = stringResource(R.string.rate_reminder_permission_error),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }

                    val buttonModifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Sizes.minTouchTarget)
                    if (isFavorite) {
                        OutlinedButton(onClick = { onFavoriteClick(office.id) }, enabled = favoritesReady, modifier = buttonModifier) {
                            Text(stringResource(R.string.remove_from_favorites))
                        }
                    } else {
                        Button(onClick = { onFavoriteClick(office.id) }, enabled = favoritesReady, modifier = buttonModifier) {
                            Text(stringResource(R.string.add_to_favorites))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Content", showBackground = true)
@Preview(name = "Content dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OfficeDetailsContentPreview() {
    RateRadarTheme { OfficeDetailsScreen(PreviewData.content, {}, {}, {}) }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun OfficeDetailsLoadingPreview() {
    RateRadarTheme { OfficeDetailsScreen(PreviewData.loading, {}, {}, {}) }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun OfficeDetailsEmptyPreview() {
    RateRadarTheme { OfficeDetailsScreen(PreviewData.empty, {}, {}, {}) }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun OfficeDetailsErrorPreview() {
    RateRadarTheme { OfficeDetailsScreen(PreviewData.error, {}, {}, {}) }
}
