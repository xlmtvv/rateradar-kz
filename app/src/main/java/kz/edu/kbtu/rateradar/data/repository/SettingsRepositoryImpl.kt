package kz.edu.kbtu.rateradar.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kz.edu.kbtu.rateradar.domain.model.AppSettings
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.model.ThemeMode
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository

/** Saves user choices with DataStore Preferences. Missing or unknown values fall back to defaults. */
class SettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            val defaults = AppSettings()
            AppSettings(
                city = City.fromId(preferences[CITY]) ?: defaults.city,
                currency = Currency.fromCode(preferences[CURRENCY]) ?: defaults.currency,
                sortOrder = SortOrder.entries.find { it.name == preferences[SORT_ORDER] } ?: defaults.sortOrder,
                themeMode = ThemeMode.entries.find { it.name == preferences[THEME_MODE] } ?: defaults.themeMode,
            )
        }

    override suspend fun setCity(city: City) {
        dataStore.edit { it[CITY] = city.id }
    }

    override suspend fun setCurrency(currency: Currency) {
        dataStore.edit { it[CURRENCY] = currency.name }
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { it[SORT_ORDER] = sortOrder.name }
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = themeMode.name }
    }

    private companion object {
        val CITY = stringPreferencesKey("city")
        val CURRENCY = stringPreferencesKey("currency")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
