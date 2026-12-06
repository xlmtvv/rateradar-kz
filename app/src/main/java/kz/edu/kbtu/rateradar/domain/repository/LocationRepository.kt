package kz.edu.kbtu.rateradar.domain.repository

import kz.edu.kbtu.rateradar.domain.model.GeoPoint

interface LocationRepository {
    /** Returns null when location permission is not granted or the location is unknown. */
    suspend fun getCurrentLocation(): GeoPoint?
}
