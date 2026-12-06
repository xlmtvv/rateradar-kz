package kz.edu.kbtu.rateradar.data.remote

import retrofit2.http.GET

/** Our backend (backend/update_offices.py) publishes all offices as one JSON file. */
interface RateRadarApi {

    @GET("api/v1/offices.json")
    suspend fun getOffices(): OfficesResponseDto

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/xlmtvv/rateradar-kz/data/"
    }
}
