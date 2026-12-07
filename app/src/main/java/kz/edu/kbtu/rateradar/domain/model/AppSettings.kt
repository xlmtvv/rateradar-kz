package kz.edu.kbtu.rateradar.domain.model

data class AppSettings(
    val city: City = City.ALMATY,
    val currency: Currency = Currency.USD,
    val sortOrder: SortOrder = SortOrder.BEST_SELL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}
