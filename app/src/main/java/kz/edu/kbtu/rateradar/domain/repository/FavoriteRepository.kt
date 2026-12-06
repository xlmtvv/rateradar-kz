package kz.edu.kbtu.rateradar.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.edu.kbtu.rateradar.domain.model.Favorite

/** Favorites of the signed-in user. */
interface FavoriteRepository {
    fun observeFavorites(): Flow<List<Favorite>>

    fun observeFavorite(officeId: String): Flow<Favorite?>

    suspend fun addFavorite(favorite: Favorite): Result<Unit>

    suspend fun updateNote(officeId: String, note: String): Result<Unit>

    suspend fun removeFavorite(officeId: String): Result<Unit>
}
