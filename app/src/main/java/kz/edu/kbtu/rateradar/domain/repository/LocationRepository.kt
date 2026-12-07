package kz.edu.kbtu.rateradar.domain.repository

import kz.edu.kbtu.rateradar.domain.model.GeoPoint

interface LocationRepository {
    suspend fun getCurrentLocation(): GeoPoint?
}
