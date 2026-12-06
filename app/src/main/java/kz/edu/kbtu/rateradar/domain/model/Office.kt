package kz.edu.kbtu.rateradar.domain.model

data class Office(
    val id: String,
    val city: City,
    val name: String,
    val address: String,
    val phone: String?,
    val workingHours: String?,
    val location: GeoPoint,
    val updatedAtMillis: Long,
    val rates: List<CurrencyRate>,
) {
    fun rateFor(currency: Currency): CurrencyRate? = rates.find { it.currency == currency }
}

/** [buy] is the price the office pays for 1 unit, [sell] is the price it asks, both in tenge. */
data class CurrencyRate(
    val currency: Currency,
    val buy: Double,
    val sell: Double,
)
