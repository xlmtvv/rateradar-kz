package kz.edu.kbtu.rateradar.domain

import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.CurrencyRate
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyRateTest {

    private val usd = CurrencyRate(Currency.USD, buy = 455.0, sell = 458.0)

    @Test
    fun buyingFromTheOfficeUsesItsSellRate() {
        assertEquals(45_800.0, usd.costToBuy(100.0), 0.001)
    }

    @Test
    fun sellingToTheOfficeUsesItsBuyRate() {
        assertEquals(45_500.0, usd.incomeFromSelling(100.0), 0.001)
    }
}
