package kz.edu.kbtu.rateradar.domain.model

/** User choices that are kept after the app is closed. */
data class AppSettings(
    val city: City = City.ALMATY,
    val currency: Currency = Currency.USD,
    val sortOrder: SortOrder = SortOrder.BEST_SELL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}
