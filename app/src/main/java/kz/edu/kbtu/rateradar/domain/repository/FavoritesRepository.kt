package kz.edu.kbtu.rateradar.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.edu.kbtu.rateradar.domain.model.ExchangeOffice
import kz.edu.kbtu.rateradar.domain.model.FavoriteOffice

interface FavoritesRepository {
    fun observe(uid: String): Flow<List<FavoriteOffice>>
    suspend fun add(uid: String, office: ExchangeOffice)
    suspend fun setPinned(uid: String, id: String, pinned: Boolean)
    suspend fun remove(uid: String, id: String)
}
