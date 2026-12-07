package kz.edu.kbtu.rateradar.data.repository

import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kz.edu.kbtu.rateradar.data.local.OfficeDao
import kz.edu.kbtu.rateradar.data.mapper.toDomain
import kz.edu.kbtu.rateradar.data.mapper.toEntity
import kz.edu.kbtu.rateradar.data.remote.RateRadarApi
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.domain.repository.OfficeRepository
import retrofit2.HttpException

/**
 * Offline-first: screens always read offices from Room,
 * and [refreshOffices] replaces the Room cache with fresh data from the API.
 */
class OfficeRepositoryImpl(
    private val api: RateRadarApi,
    private val officeDao: OfficeDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : OfficeRepository {

    override fun observeOffices(city: City): Flow<List<Office>> =
        officeDao.observeByCity(city.id).map { entities -> entities.mapNotNull { it.toDomain() } }

    override fun observeOffice(id: String): Flow<Office?> =
        officeDao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun refreshOffices(): Result<Unit> = withContext(ioDispatcher) {
        try {
            val offices = api.getOffices().offices.orEmpty().mapNotNull { it.toEntity() }
            if (offices.isNotEmpty()) officeDao.replaceAll(offices)
            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(e)
        } catch (e: JsonParseException) {
            // The file was downloaded but its JSON is broken.
            Result.failure(e)
        }
    }
}
