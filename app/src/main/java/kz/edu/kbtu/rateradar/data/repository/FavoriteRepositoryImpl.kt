package kz.edu.kbtu.rateradar.data.repository

import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kz.edu.kbtu.rateradar.data.mapper.FIELD_NAME
import kz.edu.kbtu.rateradar.data.mapper.FIELD_NOTE
import kz.edu.kbtu.rateradar.data.mapper.toDocument
import kz.edu.kbtu.rateradar.data.mapper.toFavorite
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository

/** Favorites live in Firestore at users/{uid}/favorites/{officeId}. Only the owner can read them (firestore.rules). */
class FavoriteRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : FavoriteRepository {

    override fun observeFavorites(): Flow<List<Favorite>> = flow {
        val updates = favorites().orderBy(FIELD_NAME).snapshots()
        emitAll(updates.map { snapshot -> snapshot.documents.map { it.toFavorite() } })
    }

    override fun observeFavorite(officeId: String): Flow<Favorite?> = flow {
        val updates = favorites().document(officeId).snapshots()
        emitAll(updates.map { document -> if (document.exists()) document.toFavorite() else null })
    }

    override suspend fun addFavorite(favorite: Favorite): Result<Unit> = write {
        favorites().document(favorite.officeId).set(favorite.toDocument()).await()
    }

    override suspend fun updateNote(officeId: String, note: String): Result<Unit> = write {
        favorites().document(officeId).update(FIELD_NOTE, note).await()
    }

    override suspend fun removeFavorite(officeId: String): Result<Unit> = write {
        favorites().document(officeId).delete().await()
    }

    private fun favorites(): CollectionReference {
        val uid = checkNotNull(auth.currentUser?.uid) { "The user is not signed in" }
        return firestore.collection("users").document(uid).collection("favorites")
    }

    private suspend fun write(action: suspend () -> Unit): Result<Unit> =
        try {
            action()
            Result.success(Unit)
        } catch (e: FirebaseException) {
            Result.failure(e)
        } catch (e: IllegalStateException) {
            Result.failure(e)
        }
}
