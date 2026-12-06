package kz.edu.kbtu.rateradar.domain.repository

import kz.edu.kbtu.rateradar.domain.model.ExchangeRate

class RateServerException(val statusCode: Int) : Exception()

interface ExchangeRateRepository {
    suspend fun getItems(): List<ExchangeRate>
}
