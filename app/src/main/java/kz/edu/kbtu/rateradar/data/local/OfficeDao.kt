package kz.edu.kbtu.rateradar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficeDao {

    @Query("SELECT * FROM offices WHERE city = :city ORDER BY name")
    fun observeByCity(city: String): Flow<List<OfficeEntity>>

    @Query("SELECT * FROM offices WHERE id = :id")
    fun observeById(id: String): Flow<OfficeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(offices: List<OfficeEntity>)

    @Query("DELETE FROM offices")
    suspend fun deleteAll()

    /** Replaces the whole cache in one transaction, so the screen never sees an empty table. */
    @Transaction
    suspend fun replaceAll(offices: List<OfficeEntity>) {
        deleteAll()
        insertAll(offices)
    }
}
