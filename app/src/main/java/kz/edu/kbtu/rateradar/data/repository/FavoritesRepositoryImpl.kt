package kz.edu.kbtu.rateradar.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kz.edu.kbtu.rateradar.domain.model.ExchangeOffice
import kz.edu.kbtu.rateradar.domain.model.FavoriteOffice
import kz.edu.kbtu.rateradar.domain.repository.FavoritesRepository

class FavoritesRepositoryImpl(private val db: FirebaseFirestore) : FavoritesRepository {
    private fun favorites(uid: String) = db.collection("users").document(uid).collection("favorites")

    override fun observe(uid: String) = favorites(uid).snapshots().map { snapshot ->
        snapshot.toObjects(FavoriteOffice::class.java).sortedWith(
            compareByDescending<FavoriteOffice> { it.pinned }.thenBy { it.name }
        )
    }

    override suspend fun add(uid: String, office: ExchangeOffice) {
        val favorite = FavoriteOffice(
            name = office.name,
            city = office.city,
            usdBuy = office.usdBuy,
            usdSell = office.usdSell,
            updatedAt = office.updatedAt,
        )
        favorites(uid).document(office.id.toString()).set(favorite).await()
    }

    override suspend fun setPinned(uid: String, id: String, pinned: Boolean) {
        favorites(uid).document(id).update("pinned", pinned).await()
    }

    override suspend fun remove(uid: String, id: String) {
        favorites(uid).document(id).delete().await()
    }
}
