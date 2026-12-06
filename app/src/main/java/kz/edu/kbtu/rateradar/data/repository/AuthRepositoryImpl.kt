package kz.edu.kbtu.rateradar.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository

class AuthRepositoryImpl(private val auth: FirebaseAuth) : AuthRepository {
    override val currentUserId get() = auth.currentUser?.uid
    override val currentEmail get() = auth.currentUser?.email

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override fun signOut() = auth.signOut()
}
