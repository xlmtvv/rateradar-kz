package kz.edu.kbtu.rateradar.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Room can't store a list in one column, so the rates are saved as a JSON string. */
class RatesConverter {
    private val gson = Gson()
    private val ratesType = object : TypeToken<List<RateEntity>>() {}.type

    @TypeConverter
    fun ratesToJson(rates: List<RateEntity>): String = gson.toJson(rates)

    @TypeConverter
    fun jsonToRates(json: String): List<RateEntity> = gson.fromJson(json, ratesType)
}
