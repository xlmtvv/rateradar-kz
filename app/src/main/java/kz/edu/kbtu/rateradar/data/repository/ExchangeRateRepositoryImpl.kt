package kz.edu.kbtu.rateradar.data.repository

import kz.edu.kbtu.rateradar.data.remote.ApiService
import kz.edu.kbtu.rateradar.domain.model.ExchangeRate
import kz.edu.kbtu.rateradar.domain.repository.ExchangeRateRepository
import kz.edu.kbtu.rateradar.domain.repository.RateServerException
import retrofit2.HttpException

class ExchangeRateRepositoryImpl(
    private val apiService: ApiService,
) : ExchangeRateRepository {
    override suspend fun getItems(): List<ExchangeRate> {
        val rates = try {
            apiService.getRates()
        } catch (e: HttpException) {
            throw RateServerException(e.code())
        }
        return rates.map { rate ->
            ExchangeRate(date = rate.date, base = rate.base, quote = rate.quote, rate = rate.rate)
        }
    }
}
