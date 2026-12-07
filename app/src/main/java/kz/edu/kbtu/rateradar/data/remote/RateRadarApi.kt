package kz.edu.kbtu.rateradar.data.remote

import retrofit2.http.GET

interface RateRadarApi {

    @GET("api/v1/offices")
    suspend fun getOffices(): OfficesResponseDto

    companion object {
        const val BASE_URL = "https://rateradar-213-155-21-106.sslip.io/"
    }
}
