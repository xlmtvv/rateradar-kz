package kz.edu.kbtu.rateradar.data.repository

import kz.edu.kbtu.rateradar.data.remote.ApiService
import kz.edu.kbtu.rateradar.domain.model.ExchangeRate
import kz.edu.kbtu.rateradar.domain.repository.ExchangeRateRepository

class ExchangeRateRepositoryImpl(
    private val apiService: ApiService,
) : ExchangeRateRepository {
    override suspend fun getItems(): List<ExchangeRate> {
        return apiService.getRates().map { rate ->
            ExchangeRate(date = rate.date, base = rate.base, quote = rate.quote, rate = rate.rate)
        }
    }
}
