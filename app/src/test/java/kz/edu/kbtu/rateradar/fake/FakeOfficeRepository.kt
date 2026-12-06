package kz.edu.kbtu.rateradar.fake

import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.domain.repository.OfficeRepository

/** Works like the real repository: screens read the "cache", refresh copies [serverOffices] into it. */
class FakeOfficeRepository(
    cachedOffices: List<Office> = emptyList(),
    var serverOffices: List<Office> = emptyList(),
    var isOnline: Boolean = true,
) : OfficeRepository {
    private val cache = MutableStateFlow(cachedOffices)

    override fun observeOffices(city: City): Flow<List<Office>> =
        cache.map { offices -> offices.filter { it.city == city } }

    override fun observeOffice(id: String): Flow<Office?> =
        cache.map { offices -> offices.find { it.id == id } }

    override suspend fun refreshOffices(): Result<Unit> {
        if (!isOnline) return Result.failure(IOException("No connection"))
        cache.value = serverOffices
        return Result.success(Unit)
    }
}
