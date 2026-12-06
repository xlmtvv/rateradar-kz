package kz.edu.kbtu.rateradar.presentation.offices

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.presentation.common.PreviewData
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus
import kz.edu.kbtu.rateradar.presentation.components.EmptyState
import kz.edu.kbtu.rateradar.presentation.components.ErrorState
import kz.edu.kbtu.rateradar.presentation.components.LoadingState
import kz.edu.kbtu.rateradar.presentation.components.LocationRationaleCard
import kz.edu.kbtu.rateradar.presentation.components.OfficeCard
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/** The list of exchange offices with city, currency, search and sort controls. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficesScreen(
    state: OfficesUiState,
    query: String,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onCitySelected: (City) -> Unit,
    onCurrencySelected: (Currency) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onRefresh: () -> Unit,
    onOfficeClick: (String) -> Unit,
    onFavoriteClick: (Office) -> Unit,
    onAllowLocationClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onLocationRationaleDismiss: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { CitySelector(city = state.city, onCitySelected = onCitySelected) },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh_rates))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing && state.status != ScreenStatus.LOADING,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Empty and Content both show the list with the search field. They are one Crossfade
            // state, so the field is not recreated (and the keyboard stays) when nothing is found.
            val shownStatus = if (state.status == ScreenStatus.EMPTY) ScreenStatus.CONTENT else state.status
            Crossfade(targetState = shownStatus, label = "offices status") { status ->
                when (status) {
                    ScreenStatus.LOADING -> LoadingState()
                    ScreenStatus.ERROR -> ErrorState(
                        title = stringResource(R.string.offices_error_title),
                        onRetry = onRefresh,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    )
                    ScreenStatus.CONTENT, ScreenStatus.EMPTY -> OfficesList(
                        state = state,
                        query = query,
                        onQueryChange = onQueryChange,
                        onCurrencySelected = onCurrencySelected,
                        onSortOrderSelected = onSortOrderSelected,
                        onOfficeClick = onOfficeClick,
                        onFavoriteClick = onFavoriteClick,
                        onAllowLocationClick = onAllowLocationClick,
                        onOpenSettingsClick = onOpenSettingsClick,
                        onLocationRationaleDismiss = onLocationRationaleDismiss,
                    )
                }
            }
        }
    }
}

/**
 * The search field, chips and header are items of the same list as the cards,
 * so in landscape they scroll away and leave the space to the offices.
 */
@Composable
private fun OfficesList(
    state: OfficesUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onCurrencySelected: (Currency) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onOfficeClick: (String) -> Unit,
    onFavoriteClick: (Office) -> Unit,
    onAllowLocationClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onLocationRationaleDismiss: () -> Unit,
) {
    val itemModifier = Modifier.widthIn(max = Sizes.contentMaxWidth)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Spacing.sm, bottom = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "search") {
            OfficesSearchField(
                query = query,
                onQueryChange = onQueryChange,
                modifier = itemModifier.padding(horizontal = Spacing.lg),
            )
        }
        item(key = "currencies") {
            CurrencyChips(
                selectedCurrency = state.currency,
                onCurrencySelected = onCurrencySelected,
                modifier = itemModifier.padding(top = Spacing.md),
            )
        }
        item(key = "header") {
            OfficesListHeader(
                officeCount = state.offices.size,
                sortOrder = state.sortOrder,
                onSortOrderSelected = onSortOrderSelected,
                modifier = itemModifier.padding(top = Spacing.sm),
            )
        }
        item(key = "location") {
            AnimatedVisibility(visible = state.showLocationRationale) {
                LocationRationaleCard(
                    onAllowClick = onAllowLocationClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    onDismiss = onLocationRationaleDismiss,
                    modifier = itemModifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                )
            }
        }
        if (state.offices.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Outlined.SearchOff,
                    title = stringResource(R.string.offices_empty_title),
                    text = stringResource(R.string.offices_empty_text),
                    modifier = itemModifier.fillMaxWidth(),
                    action = if (query.isNotEmpty()) {
                        { TextButton(onClick = { onQueryChange("") }) { Text(stringResource(R.string.clear_search)) } }
                    } else {
                        null
                    },
                )
            }
        }
        items(state.offices, key = { it.office.id }) { item ->
            OfficeCard(
                item = item,
                isFavorite = item.office.id in state.favoriteIds,
                sortOrder = state.sortOrder,
                onClick = { onOfficeClick(item.office.id) },
                onFavoriteClick = { onFavoriteClick(item.office) },
                modifier = Modifier
                    .animateItem()
                    .then(itemModifier)
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            )
        }
    }
}

@Composable
private fun OfficesScreenPreview(state: OfficesUiState, query: String = "") {
    OfficesScreen(
        state = state,
        query = query,
        snackbarHostState = remember { SnackbarHostState() },
        onQueryChange = {},
        onCitySelected = {},
        onCurrencySelected = {},
        onSortOrderSelected = {},
        onRefresh = {},
        onOfficeClick = {},
        onFavoriteClick = {},
        onAllowLocationClick = {},
        onOpenSettingsClick = {},
        onLocationRationaleDismiss = {},
    )
}

private val contentState = OfficesUiState(
    offices = PreviewData.officesWithRates,
    favoriteIds = setOf(PreviewData.office.id),
    status = ScreenStatus.CONTENT,
)

@Preview(showBackground = true)
@Composable
private fun OfficesContentPreview() {
    RateRadarTheme(darkTheme = false) { OfficesScreenPreview(contentState) }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OfficesContentDarkPreview() {
    RateRadarTheme(darkTheme = true) {
        OfficesScreenPreview(contentState.copy(sortOrder = SortOrder.NEAREST, showLocationRationale = true))
    }
}

@Preview(showBackground = true)
@Composable
private fun OfficesLoadingPreview() {
    RateRadarTheme(darkTheme = false) { OfficesScreenPreview(OfficesUiState(status = ScreenStatus.LOADING)) }
}

@Preview(showBackground = true)
@Composable
private fun OfficesEmptyPreview() {
    RateRadarTheme(darkTheme = false) {
        OfficesScreenPreview(OfficesUiState(status = ScreenStatus.EMPTY), query = "abc")
    }
}

@Preview(showBackground = true)
@Composable
private fun OfficesErrorPreview() {
    RateRadarTheme(darkTheme = false) { OfficesScreenPreview(OfficesUiState(status = ScreenStatus.ERROR)) }
}
