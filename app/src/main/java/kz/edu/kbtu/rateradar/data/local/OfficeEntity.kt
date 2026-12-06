package kz.edu.kbtu.rateradar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offices")
data class OfficeEntity(
    @PrimaryKey val id: String,
    val city: String,
    val name: String,
    val address: String,
    val phone: String?,
    val workingHours: String?,
    val latitude: Double,
    val longitude: Double,
    val updatedAtMillis: Long,
    val rates: List<RateEntity>,
)

/** Stored inside [OfficeEntity] as JSON text, see [RatesConverter]. */
data class RateEntity(
    val currency: String,
    val buy: Double,
    val sell: Double,
)
