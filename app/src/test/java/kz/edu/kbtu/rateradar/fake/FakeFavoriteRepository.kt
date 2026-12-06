package kz.edu.kbtu.rateradar.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository

class FakeFavoriteRepository(favorites: List<Favorite> = emptyList()) : FavoriteRepository {
    val favorites = MutableStateFlow(favorites)

    override fun observeFavorites(): Flow<List<Favorite>> = favorites

    override fun observeFavorite(officeId: String): Flow<Favorite?> =
        favorites.map { list -> list.find { it.officeId == officeId } }

    override suspend fun addFavorite(favorite: Favorite): Result<Unit> {
        favorites.update { list -> (list + favorite).sortedBy { it.name } }
        return Result.success(Unit)
    }

    override suspend fun updateNote(officeId: String, note: String): Result<Unit> {
        favorites.update { list -> list.map { if (it.officeId == officeId) it.copy(note = note) else it } }
        return Result.success(Unit)
    }

    override suspend fun removeFavorite(officeId: String): Result<Unit> {
        favorites.update { list -> list.filterNot { it.officeId == officeId } }
        return Result.success(Unit)
    }
}
