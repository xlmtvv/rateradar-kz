package kz.edu.kbtu.rateradar.fake

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kz.edu.kbtu.rateradar.domain.model.AppSettings
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.model.ThemeMode
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository

class FakeSettingsRepository(settings: AppSettings = AppSettings()) : SettingsRepository {
    override val settings = MutableStateFlow(settings)

    override suspend fun setCity(city: City) = settings.update { it.copy(city = city) }

    override suspend fun setCurrency(currency: Currency) = settings.update { it.copy(currency = currency) }

    override suspend fun setSortOrder(sortOrder: SortOrder) = settings.update { it.copy(sortOrder = sortOrder) }

    override suspend fun setThemeMode(themeMode: ThemeMode) = settings.update { it.copy(themeMode = themeMode) }
}
