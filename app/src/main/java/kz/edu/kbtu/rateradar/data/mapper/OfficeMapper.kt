package kz.edu.kbtu.rateradar.data.mapper

import kz.edu.kbtu.rateradar.data.local.OfficeEntity
import kz.edu.kbtu.rateradar.data.local.RateEntity
import kz.edu.kbtu.rateradar.data.remote.OfficeDto
import kz.edu.kbtu.rateradar.data.remote.RateDto
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.CurrencyRate
import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.model.Office

/** JSON from the backend → Room row. Returns null when an important field is missing. */
fun OfficeDto.toEntity(): OfficeEntity? {
    val id = id ?: return null
    val city = City.fromId(city) ?: return null
    val latitude = latitude ?: return null
    val longitude = longitude ?: return null
    val rates = rates.orEmpty().mapNotNull { it.toEntity() }
    if (rates.isEmpty()) return null

    return OfficeEntity(
        id = id,
        city = city.id,
        name = name.orEmpty().trim(),
        address = address.orEmpty().trim(),
        phone = phone,
        workingHours = workingHours,
        latitude = latitude,
        longitude = longitude,
        updatedAtMillis = (updatedAt ?: 0L) * 1000,
        rates = rates,
    )
}

private fun RateDto.toEntity(): RateEntity? {
    val currency = Currency.fromCode(currency) ?: return null
    val buy = buy ?: return null
    val sell = sell ?: return null
    if (buy <= 0 || sell <= 0) return null
    return RateEntity(currency = currency.name, buy = buy, sell = sell)
}

/** Room row → domain model used by the rest of the app. */
fun OfficeEntity.toDomain(): Office? {
    val city = City.fromId(city) ?: return null
    return Office(
        id = id,
        city = city,
        name = name,
        address = address,
        phone = phone,
        workingHours = workingHours,
        location = GeoPoint(latitude, longitude),
        updatedAtMillis = updatedAtMillis,
        rates = rates.mapNotNull { rate ->
            Currency.fromCode(rate.currency)?.let { CurrencyRate(it, rate.buy, rate.sell) }
        },
    )
}
