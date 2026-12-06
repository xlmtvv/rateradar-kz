package kz.edu.kbtu.rateradar.fake

import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.CurrencyRate
import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.model.Office

fun testOffice(
    id: String,
    name: String = "Office $id",
    city: City = City.ALMATY,
    usdBuy: Double = 456.0,
    usdSell: Double = 458.0,
    location: GeoPoint = GeoPoint(43.24, 76.92),
    address: String = "Abay Ave $id",
) = Office(
    id = id,
    city = city,
    name = name,
    address = address,
    phone = null,
    workingHours = null,
    location = location,
    updatedAtMillis = 0L,
    rates = listOf(CurrencyRate(Currency.USD, usdBuy, usdSell)),
)
