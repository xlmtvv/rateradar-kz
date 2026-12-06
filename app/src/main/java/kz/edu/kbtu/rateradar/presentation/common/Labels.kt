package kz.edu.kbtu.rateradar.presentation.common

import androidx.annotation.StringRes
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.model.ThemeMode

// The domain layer knows nothing about Android, so translated names live here.

@StringRes
fun City.labelRes(): Int = when (this) {
    City.ALMATY -> R.string.city_almaty
    City.ASTANA -> R.string.city_astana
    City.SHYMKENT -> R.string.city_shymkent
    City.PAVLODAR -> R.string.city_pavlodar
}

@StringRes
fun Currency.nameRes(): Int = when (this) {
    Currency.USD -> R.string.currency_usd
    Currency.EUR -> R.string.currency_eur
    Currency.RUB -> R.string.currency_rub
    Currency.CNY -> R.string.currency_cny
    Currency.GBP -> R.string.currency_gbp
    Currency.KGS -> R.string.currency_kgs
}

@StringRes
fun SortOrder.labelRes(): Int = when (this) {
    SortOrder.BEST_BUY -> R.string.sort_best_buy
    SortOrder.BEST_SELL -> R.string.sort_best_sell
    SortOrder.NEAREST -> R.string.sort_nearest
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}
