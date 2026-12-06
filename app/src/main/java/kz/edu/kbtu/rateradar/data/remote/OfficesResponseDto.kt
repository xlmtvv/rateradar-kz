package kz.edu.kbtu.rateradar.data.remote

import com.google.gson.annotations.SerializedName

// Fields are nullable because the JSON comes from the network and may miss a value.

data class OfficesResponseDto(
    @SerializedName("generated_at") val generatedAt: String?,
    @SerializedName("offices") val offices: List<OfficeDto>?,
)

data class OfficeDto(
    @SerializedName("id") val id: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("working_hours") val workingHours: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("updated_at") val updatedAt: Long?,
    @SerializedName("rates") val rates: List<RateDto>?,
)

data class RateDto(
    @SerializedName("currency") val currency: String?,
    @SerializedName("buy") val buy: Double?,
    @SerializedName("sell") val sell: Double?,
)
