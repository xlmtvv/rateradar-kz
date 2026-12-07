package kz.edu.kbtu.rateradar.domain.model

data class OfficeWithRate(
    val office: Office,
    val rate: CurrencyRate,
    val distanceKm: Double?,
)
