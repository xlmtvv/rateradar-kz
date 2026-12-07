package kz.edu.kbtu.rateradar.domain

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.model.OfficeFilter
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.usecase.GetOfficesUseCase
import kz.edu.kbtu.rateradar.fake.FakeOfficeRepository
import kz.edu.kbtu.rateradar.fake.testOffice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetOfficesUseCaseTest {

    private val cheap = testOffice("1", name = "Cheap", usdBuy = 450.0, usdSell = 452.0, location = GeoPoint(43.30, 76.95))
    private val generous = testOffice("2", name = "Generous", usdBuy = 457.0, usdSell = 460.0, location = GeoPoint(43.24, 76.92))
    private val astana = testOffice("3", name = "Astana office", city = City.ASTANA)

    private val getOffices = GetOfficesUseCase(FakeOfficeRepository(cachedOffices = listOf(cheap, generous, astana)))

    private fun filter(sortOrder: SortOrder, query: String = "", location: GeoPoint? = null) =
        OfficeFilter(City.ALMATY, Currency.USD, sortOrder, query, location)

    @Test
    fun bestBuySortsByHighestBuyRate() = runTest {
        val result = getOffices(filter(SortOrder.BEST_BUY)).first()

        assertEquals(listOf("2", "1"), result.map { it.office.id })
    }

    @Test
    fun bestSellSortsByLowestSellRate() = runTest {
        val result = getOffices(filter(SortOrder.BEST_SELL)).first()

        assertEquals(listOf("1", "2"), result.map { it.office.id })
    }

    @Test
    fun equalSellRateIsDecidedByHigherBuyRate() = runTest {
        val low = testOffice("4", usdBuy = 450.0, usdSell = 458.0)
        val high = testOffice("5", usdBuy = 455.0, usdSell = 458.0)
        val getOffices = GetOfficesUseCase(FakeOfficeRepository(cachedOffices = listOf(low, high)))

        val result = getOffices(filter(SortOrder.BEST_SELL)).first()

        assertEquals(listOf("5", "4"), result.map { it.office.id })
    }

    @Test
    fun nearestSortsByDistanceAndFillsIt() = runTest {
        val user = GeoPoint(43.238, 76.920)

        val result = getOffices(filter(SortOrder.NEAREST, location = user)).first()

        assertEquals(listOf("2", "1"), result.map { it.office.id })
        assertTrue(result.all { it.distanceKm != null })
    }

    @Test
    fun nearestWithoutLocationSortsByBestSellRate() = runTest {
        val getOffices = GetOfficesUseCase(FakeOfficeRepository(cachedOffices = listOf(generous, cheap)))

        val result = getOffices(filter(SortOrder.NEAREST, location = null)).first()

        assertEquals(listOf("1", "2"), result.map { it.office.id })
    }

    @Test
    fun searchMatchesNameIgnoringCase() = runTest {
        val result = getOffices(filter(SortOrder.BEST_BUY, query = "  generous ")).first()

        assertEquals(listOf("2"), result.map { it.office.id })
    }

    @Test
    fun officesWithoutSelectedCurrencyAreHidden() = runTest {
        val result = getOffices(filter(SortOrder.BEST_BUY).copy(currency = Currency.EUR)).first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun distanceBetweenAlmatyAndAstanaIsAbout970Km() {
        val almaty = GeoPoint(43.238, 76.946)
        val astana = GeoPoint(51.169, 71.449)

        assertEquals(970.0, almaty.distanceKmTo(astana), 15.0)
    }
}
