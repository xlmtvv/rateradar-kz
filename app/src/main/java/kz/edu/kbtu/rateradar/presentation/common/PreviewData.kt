package kz.edu.kbtu.rateradar.presentation.common

import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.CurrencyRate
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.domain.model.OfficeWithRate

/** Fake data for @Preview functions only. */
object PreviewData {

    private val rates = listOf(
        CurrencyRate(Currency.USD, buy = 456.5, sell = 458.0),
        CurrencyRate(Currency.EUR, buy = 531.0, sell = 535.5),
        CurrencyRate(Currency.RUB, buy = 5.62, sell = 5.78),
        CurrencyRate(Currency.CNY, buy = 62.1, sell = 64.0),
        CurrencyRate(Currency.GBP, buy = 610.0, sell = 619.0),
        CurrencyRate(Currency.KGS, buy = 5.1, sell = 5.4),
    )

    val office = Office(
        id = "64",
        city = City.ALMATY,
        name = "TRUMP (АКА)",
        address = "ул. Ауэзова, 128",
        phone = "+7 (727) 275-33-33",
        workingHours = "Ежедневно 09:00–20:00",
        location = GeoPoint(43.22, 76.90),
        updatedAtMillis = System.currentTimeMillis() - 12 * 60 * 1000,
        rates = rates,
    )

    private val secondOffice = office.copy(
        id = "65",
        name = "Exchange 24",
        address = "пр. Абая, 10",
        rates = rates.map { it.copy(buy = it.buy - 0.5, sell = it.sell + 0.5) },
    )

    val officesWithRates = listOf(
        OfficeWithRate(office, rates.first(), distanceKm = 0.35),
        OfficeWithRate(secondOffice, secondOffice.rates.first(), distanceKm = 1.2),
    )

    val favorites = listOf(
        Favorite(office.id, office.name, office.address, note = "Good rates, small queue"),
        Favorite(secondOffice.id, secondOffice.name, secondOffice.address),
    )
}
