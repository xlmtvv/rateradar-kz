package kz.edu.kbtu.rateradar.data.remote

import retrofit2.http.GET

/** Our backend (backend/server.py) runs on a server and refreshes the rates from kurs.kz every 10 minutes. */
interface RateRadarApi {

    @GET("api/v1/offices")
    suspend fun getOffices(): OfficesResponseDto

    companion object {
        const val BASE_URL = "https://rateradar-213-155-21-106.sslip.io/"
    }
}
