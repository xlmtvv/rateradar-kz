package kz.edu.kbtu.rateradar.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.OfficeWithRate
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.presentation.common.PreviewData
import kz.edu.kbtu.rateradar.presentation.common.formatDistance
import kz.edu.kbtu.rateradar.presentation.common.formatRate
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.RateTextStyle
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/**
 * One office in the list: name, address, buy and sell rates, distance and a heart.
 * The rate the list is sorted by is drawn in the primary color.
 */
@Composable
fun OfficeCard(
    item: OfficeWithRate,
    isFavorite: Boolean,
    sortOrder: SortOrder,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val office = item.office
    val buy = formatRate(item.rate.buy)
    val sell = formatRate(item.rate.sell)
    val distance = item.distanceKm?.let { formatDistance(it) }
    // TalkBack reads the whole card as one sentence.
    val description = listOfNotNull(
        stringResource(R.string.rate_description, office.name, buy, sell),
        distance,
    ).joinToString(", ")

    OutlinedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = office.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = office.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                // Moved to the corner so the icon lines up with the card padding.
                FavoriteToggle(
                    isFavorite = isFavorite,
                    officeName = office.name,
                    onClick = onFavoriteClick,
                    modifier = Modifier.offset(x = Spacing.md, y = -Spacing.md),
                )
            }
            Spacer(Modifier.height(Spacing.md))
            Row(verticalAlignment = Alignment.Bottom) {
                RateColumn(
                    label = stringResource(R.string.buy),
                    value = buy,
                    isHighlighted = sortOrder == SortOrder.BEST_BUY,
                    modifier = Modifier.weight(1f),
                )
                RateColumn(
                    label = stringResource(R.string.sell),
                    value = sell,
                    isHighlighted = sortOrder == SortOrder.BEST_SELL,
                    modifier = Modifier.weight(1f),
                )
                if (distance != null) {
                    Text(
                        text = distance,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RateColumn(
    label: String,
    value: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val valueColor: Color =
        if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.xs))
        Text(text = value, style = RateTextStyle, color = valueColor)
    }
}

@Preview
@Composable
private fun OfficeCardPreview() {
    RateRadarTheme(darkTheme = false) {
        OfficeCard(
            item = PreviewData.officesWithRates.first(),
            isFavorite = true,
            sortOrder = SortOrder.BEST_SELL,
            onClick = {},
            onFavoriteClick = {},
        )
    }
}
