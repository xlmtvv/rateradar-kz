package kz.edu.kbtu.rateradar.presentation.details

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.presentation.common.PreviewData
import kz.edu.kbtu.rateradar.presentation.common.formatUpdatedAgo
import kz.edu.kbtu.rateradar.presentation.components.EmptyState
import kz.edu.kbtu.rateradar.presentation.components.ErrorState
import kz.edu.kbtu.rateradar.presentation.components.FavoriteToggle
import kz.edu.kbtu.rateradar.presentation.components.LoadingState
import kz.edu.kbtu.rateradar.presentation.components.RatesTable
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/** Everything about one office: address, hours, contacts, all rates, a calculator and the user's note. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeDetailsScreen(
    state: OfficeDetailsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFavoriteClick: () -> Unit,
    onCallClick: (String) -> Unit,
    onOpenMapClick: (Office) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val content = state as? OfficeDetailsUiState.Content

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.title_office))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (content != null) {
                        FavoriteToggle(
                            isFavorite = content.isFavorite,
                            officeName = content.office.name,
                            onClick = onFavoriteClick,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val messageModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())

        when (state) {
            OfficeDetailsUiState.Loading -> LoadingState(Modifier.padding(innerPadding))
            OfficeDetailsUiState.Error -> ErrorState(
                title = stringResource(R.string.office_error_title),
                onRetry = onRetry,
                modifier = messageModifier,
            )
            OfficeDetailsUiState.NotFound -> EmptyState(
                icon = Icons.Outlined.SearchOff,
                title = stringResource(R.string.office_not_found_title),
                text = stringResource(R.string.office_not_found_text),
                modifier = messageModifier,
            )
            is OfficeDetailsUiState.Content -> OfficeDetailsContent(
                content = state,
                onCallClick = onCallClick,
                onOpenMapClick = onOpenMapClick,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        }
    }
}

@Composable
private fun OfficeDetailsContent(
    content: OfficeDetailsUiState.Content,
    onCallClick: (String) -> Unit,
    onOpenMapClick: (Office) -> Unit,
    modifier: Modifier = Modifier,
) {
    val office = content.office

    Box(
        modifier = modifier
            .fillMaxSize()
            // The keyboard of the calculator field must not cover the field.
            .imePadding()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxWidth()
                .padding(Spacing.lg),
        ) {
            OfficeInfo(office)
            Spacer(Modifier.height(Spacing.lg))
            ContactButtons(office = office, onCallClick = onCallClick, onOpenMapClick = onOpenMapClick)
            Spacer(Modifier.height(Spacing.xl))
            SectionTitle(stringResource(R.string.rates))
            Spacer(Modifier.height(Spacing.sm))
            RatesTable(rates = office.rates, selectedCurrency = content.selectedCurrency)
            val selectedRate = office.rateFor(content.selectedCurrency)
            if (selectedRate != null) {
                Spacer(Modifier.height(Spacing.xl))
                SectionTitle(stringResource(R.string.calculator))
                Spacer(Modifier.height(Spacing.sm))
                ExchangeCalculator(rate = selectedRate)
            }
            if (content.isFavorite) {
                Spacer(Modifier.height(Spacing.xl))
                NoteSection(note = content.note)
            }
        }
    }
}

@Composable
private fun OfficeInfo(office: Office) {
    Text(text = office.name, style = MaterialTheme.typography.headlineSmall)
    Spacer(Modifier.height(Spacing.xs))
    Text(
        text = office.address,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(Spacing.xs))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(Sizes.smallIcon),
        )
        Spacer(Modifier.width(Spacing.xs))
        Text(
            text = office.workingHours ?: stringResource(R.string.working_hours_unknown),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(Modifier.height(Spacing.xs))
    Text(
        text = formatUpdatedAgo(office.updatedAtMillis),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ContactButtons(
    office: Office,
    onCallClick: (String) -> Unit,
    onOpenMapClick: (Office) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        val phone = office.phone
        if (!phone.isNullOrBlank()) {
            FilledTonalButton(onClick = { onCallClick(phone) }) {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.call))
            }
        }
        OutlinedButton(onClick = { onOpenMapClick(office) }) {
            Icon(
                imageVector = Icons.Outlined.Map,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.open_in_maps))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium)
}

/** The note is edited on the Favorites tab, here it is only shown. */
@Composable
private fun NoteSection(note: String) {
    SectionTitle(stringResource(R.string.your_note))
    Spacer(Modifier.height(Spacing.sm))
    if (note.isBlank()) {
        Text(
            text = stringResource(R.string.note_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = note,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(Spacing.lg),
            )
        }
    }
}

@Composable
private fun OfficeDetailsScreenPreview(state: OfficeDetailsUiState) {
    OfficeDetailsScreen(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onBack = {},
        onRetry = {},
        onFavoriteClick = {},
        onCallClick = {},
        onOpenMapClick = {},
    )
}

private val contentState = OfficeDetailsUiState.Content(
    office = PreviewData.office,
    selectedCurrency = Currency.USD,
    isFavorite = true,
    note = "Good rates, small queue",
)

@Preview(showBackground = true)
@Composable
private fun OfficeDetailsContentPreview() {
    RateRadarTheme(darkTheme = false) { OfficeDetailsScreenPreview(contentState) }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OfficeDetailsContentDarkPreview() {
    RateRadarTheme(darkTheme = true) { OfficeDetailsScreenPreview(contentState.copy(note = "")) }
}

@Preview(showBackground = true)
@Composable
private fun OfficeDetailsLoadingPreview() {
    RateRadarTheme(darkTheme = false) { OfficeDetailsScreenPreview(OfficeDetailsUiState.Loading) }
}

@Preview(showBackground = true)
@Composable
private fun OfficeDetailsErrorPreview() {
    RateRadarTheme(darkTheme = false) { OfficeDetailsScreenPreview(OfficeDetailsUiState.Error) }
}

@Preview(showBackground = true)
@Composable
private fun OfficeDetailsNotFoundPreview() {
    RateRadarTheme(darkTheme = false) { OfficeDetailsScreenPreview(OfficeDetailsUiState.NotFound) }
}
