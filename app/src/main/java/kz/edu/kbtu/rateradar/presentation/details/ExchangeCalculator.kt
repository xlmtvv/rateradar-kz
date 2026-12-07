package kz.edu.kbtu.rateradar.presentation.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.CurrencyRate
import kz.edu.kbtu.rateradar.presentation.common.PreviewData
import kz.edu.kbtu.rateradar.presentation.theme.RateRadarTheme
import kz.edu.kbtu.rateradar.presentation.theme.RateTextStyleSmall
import kz.edu.kbtu.rateradar.presentation.theme.Spacing

private const val MAX_AMOUNT_LENGTH = 9

/** "How much is 100 USD here?" The user types an amount and sees the totals at this office's [rate]. */
@Composable
fun ExchangeCalculator(rate: CurrencyRate, modifier: Modifier = Modifier) {
    // Only this field uses the text, so it lives here. rememberSaveable keeps it after a rotation.
    var amountText by rememberSaveable { mutableStateOf("") }
    val amount = amountText.replace(',', '.').toDoubleOrNull()

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { text ->
                    // Digits and one separator only, so the text is always a number or empty.
                    val separators = text.count { it == '.' || it == ',' }
                    val onlyNumberChars = text.all { it.isDigit() || it == '.' || it == ',' }
                    if (text.length <= MAX_AMOUNT_LENGTH && separators <= 1 && onlyNumberChars) {
                        amountText = text
                    }
                },
                label = { Text(stringResource(R.string.amount_label, rate.currency.name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Spacing.md))
            TotalRow(label = stringResource(R.string.you_pay_buying), total = amount?.let { rate.costToBuy(it) })
            TotalRow(label = stringResource(R.string.you_get_selling), total = amount?.let { rate.incomeFromSelling(it) })
        }
    }
}

/** "You pay (buying)    45,800.00 ₸". A dash until the user types a number. */
@Composable
private fun TotalRow(label: String, total: Double?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = if (total != null) stringResource(R.string.total_value, total) else "—",
            style = RateTextStyleSmall,
            modifier = Modifier.padding(start = Spacing.md),
        )
    }
}

@Preview
@Composable
private fun ExchangeCalculatorPreview() {
    RateRadarTheme(darkTheme = false) {
        ExchangeCalculator(rate = PreviewData.office.rates.first())
    }
}
