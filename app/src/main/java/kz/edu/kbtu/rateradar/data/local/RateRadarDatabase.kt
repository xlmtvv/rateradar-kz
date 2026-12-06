package kz.edu.kbtu.rateradar.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [OfficeEntity::class], version = 1, exportSchema = false)
@TypeConverters(RatesConverter::class)
abstract class RateRadarDatabase : RoomDatabase() {
    abstract fun officeDao(): OfficeDao
}
