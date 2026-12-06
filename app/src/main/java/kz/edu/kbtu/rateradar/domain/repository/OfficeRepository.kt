package kz.edu.kbtu.rateradar.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Office

interface OfficeRepository {
    /** Offices of the [city] saved on the device. Emits again after every refresh. */
    fun observeOffices(city: City): Flow<List<Office>>

    fun observeOffice(id: String): Flow<Office?>

    /** Downloads fresh offices from the backend and saves them on the device. */
    suspend fun refreshOffices(): Result<Unit>
}
