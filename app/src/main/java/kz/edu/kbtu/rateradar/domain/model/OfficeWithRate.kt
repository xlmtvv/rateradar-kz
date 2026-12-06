package kz.edu.kbtu.rateradar.domain.model

/** An office together with its rate for the selected currency and the distance to the user. */
data class OfficeWithRate(
    val office: Office,
    val rate: CurrencyRate,
    val distanceKm: Double?,
)
