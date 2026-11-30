package kz.edu.kbtu.rateradar.domain.repository

import kz.edu.kbtu.rateradar.domain.model.ExchangeOffice

interface ExchangeOfficeRepository {
    val cities: List<String>

    suspend fun loadOffices(): List<ExchangeOffice>

    companion object {
        const val ALL_CITIES = "All"
    }
}
