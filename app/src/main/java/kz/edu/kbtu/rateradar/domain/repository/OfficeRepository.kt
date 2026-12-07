package kz.edu.kbtu.rateradar.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Office

interface OfficeRepository {
    fun observeOffices(city: City): Flow<List<Office>>

    fun observeOffice(id: String): Flow<Office?>

    suspend fun refreshOffices(): Result<Unit>
}
