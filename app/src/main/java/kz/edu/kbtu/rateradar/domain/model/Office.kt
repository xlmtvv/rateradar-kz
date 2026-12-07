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

data class CurrencyRate(
    val currency: Currency,
    val buy: Double,
    val sell: Double,
) {
    fun costToBuy(amount: Double): Double = amount * sell

    fun incomeFromSelling(amount: Double): Double = amount * buy
}
