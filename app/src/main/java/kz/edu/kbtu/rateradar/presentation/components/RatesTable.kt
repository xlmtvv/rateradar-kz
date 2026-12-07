package kz.edu.kbtu.rateradar.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.CurrencyRate
import kz.edu.kbtu.rateradar.presentation.common.PreviewData
import kz.edu.kbtu.rateradar.presentation.common.formatRate
import kz.edu.kbtu.rateradar.presentation.common.nameRes
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.RateTextStyleSmall
import kz.edu.kbtu.rateradar.presentation.theme.Sizes
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

/**
 * All rates of one office. The row of [selectedCurrency] has a slightly darker background.
 * Rate columns never wrap, so with a large system font the currency name moves to a new line instead of "₸".
 */
@Composable
fun RatesTable(
    rates: List<CurrencyRate>,
    selectedCurrency: Currency,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        HeaderRow()
        rates.forEach { rate ->
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            RateRow(rate = rate, isSelected = rate.currency == selectedCurrency)
        }
    }
}

@Composable
private fun HeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(Sizes.tableHeaderHeight)
            .padding(horizontal = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderText(stringResource(R.string.currency), TextAlign.Start, Modifier.weight(1f))
        HeaderText(stringResource(R.string.buy), TextAlign.End, RateColumnModifier)
        HeaderText(stringResource(R.string.sell), TextAlign.End, RateColumnModifier)
    }
}

@Composable
private fun HeaderText(text: String, textAlign: TextAlign, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
        modifier = modifier,
    )
}

@Composable
private fun RateRow(rate: CurrencyRate, isSelected: Boolean) {
    val code = rate.currency.name
    val buy = formatRate(rate.buy)
    val sell = formatRate(rate.sell)
    val description = stringResource(R.string.rate_description, code, buy, sell)
    val background = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .heightIn(min = Sizes.tableRowHeight)
            .padding(horizontal = Spacing.lg)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = code, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(rate.currency.nameRes()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        RateText(buy)
        RateText(sell)
    }
}

@Composable
private fun RateText(text: String) {
    Text(
        text = text,
        style = RateTextStyleSmall,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = RateColumnModifier,
    )
}

// The same width in the header and in the rows keeps the columns aligned; the start padding keeps them apart.
private val RateColumnModifier = Modifier
    .padding(start = Spacing.sm)
    .widthIn(min = Sizes.rateColumnWidth)

@Preview
@Composable
private fun RatesTablePreview() {
    RateRadarTheme(darkTheme = false) {
        RatesTable(rates = PreviewData.office.rates, selectedCurrency = Currency.USD)
    }
}
