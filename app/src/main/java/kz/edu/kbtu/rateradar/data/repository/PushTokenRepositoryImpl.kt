package kz.edu.kbtu.rateradar.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import kz.edu.kbtu.rateradar.domain.repository.PushTokenRepository

class PushTokenRepositoryImpl(
    private val messaging: FirebaseMessaging,
    private val db: FirebaseFirestore,
) : PushTokenRepository {
    override suspend fun sync(uid: String) {
        save(uid, messaging.token.await())
    }

    override suspend fun save(uid: String, token: String) {
        db.collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge()).await()
    }
}
