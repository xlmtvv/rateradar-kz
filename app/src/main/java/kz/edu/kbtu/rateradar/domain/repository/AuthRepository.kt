package kz.edu.kbtu.rateradar.domain.repository

import kz.edu.kbtu.rateradar.domain.model.AuthResult

interface AuthRepository {
    val isSignedIn: Boolean
    val currentUserEmail: String?

    suspend fun signIn(email: String, password: String): AuthResult

    suspend fun signUp(email: String, password: String): AuthResult

    fun signOut()
}
