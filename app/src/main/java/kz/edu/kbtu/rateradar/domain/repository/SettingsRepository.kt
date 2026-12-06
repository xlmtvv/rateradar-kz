package kz.edu.kbtu.rateradar.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.edu.kbtu.rateradar.domain.model.AppSettings
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.model.ThemeMode

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setCity(city: City)

    suspend fun setCurrency(currency: Currency)

    suspend fun setSortOrder(sortOrder: SortOrder)

    suspend fun setThemeMode(themeMode: ThemeMode)
}
