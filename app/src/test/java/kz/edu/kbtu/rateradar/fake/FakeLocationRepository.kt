package kz.edu.kbtu.rateradar.fake

import kz.edu.kbtu.rateradar.domain.model.GeoPoint
import kz.edu.kbtu.rateradar.domain.repository.LocationRepository

class FakeLocationRepository(var location: GeoPoint? = null) : LocationRepository {
    override suspend fun getCurrentLocation(): GeoPoint? = location
}
