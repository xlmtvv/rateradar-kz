package kz.edu.kbtu.rateradar.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.presentation.components.RateBlock
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.FavoriteOffice
import kz.edu.kbtu.rateradar.presentation.FavoritesUiState
import kz.edu.kbtu.rateradar.presentation.components.EmptyState
import kz.edu.kbtu.rateradar.presentation.components.LoadErrorState
import kz.edu.kbtu.rateradar.presentation.components.LoadingState
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    state: FavoritesUiState, onBack: () -> Unit, onOfficeClick: (Int) -> Unit,
    onPin: (FavoriteOffice) -> Unit, onRemove: (String) -> Unit, onRetry: () -> Unit,
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.title_favorites)) }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
            }
        })
    }) { padding ->
        val modifier = Modifier.padding(padding)
        when {
            state.loading -> LoadingState(modifier)
            state.failed -> LoadErrorState(R.string.favorites_error, onRetry, modifier)
            state.items.isEmpty() -> EmptyState(
                icon = Icons.Outlined.FavoriteBorder,
                title = stringResource(R.string.empty_favorites_title),
                message = stringResource(R.string.empty_favorites_message),
                modifier = modifier.fillMaxSize(),
            )
            else -> LazyColumn(modifier, contentPadding = PaddingValues(Spacing.large),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                items(state.items, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.clickable { item.id.toIntOrNull()?.let(onOfficeClick) }.padding(Spacing.large)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            val subtitle = if (item.updatedAt.isEmpty()) item.city
                                else stringResource(R.string.city_and_time, item.city, item.updatedAt)
                            Text(subtitle)
                            if (item.usdBuy != null && item.usdSell != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                                    RateBlock(stringResource(R.string.buy), item.usdBuy)
                                    RateBlock(stringResource(R.string.sell), item.usdSell)
                                }
                            }
                        }
                        Row(modifier = Modifier.padding(horizontal = Spacing.medium)) {
                            TextButton(onClick = { onPin(item) }) {
                                Text(stringResource(if (item.pinned) R.string.unpin else R.string.pin))
                            }
                            TextButton(onClick = { onRemove(item.id) }) {
                                Text(stringResource(R.string.remove_from_favorites))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesPreview(state: FavoritesUiState) {
    RateRadarTheme { FavoritesScreen(state, {}, {}, {}, {}, {}) }
}

@Preview(name = "Content", showBackground = true)
@Preview(name = "Content dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FavoriteContentPreview() {
    val office = FavoriteOffice(id = "1", name = "Abay Exchange", city = "Almaty", usdBuy = 512.5, usdSell = 515.0)
    FavoritesPreview(FavoritesUiState(items = listOf(office), loading = false))
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun FavoriteLoadingPreview() = FavoritesPreview(FavoritesUiState())

@Preview(name = "Empty", showBackground = true)
@Composable
private fun FavoriteEmptyPreview() = FavoritesPreview(FavoritesUiState(loading = false))

@Preview(name = "Error", showBackground = true)
@Composable
private fun FavoriteErrorPreview() = FavoritesPreview(FavoritesUiState(loading = false, failed = true))
