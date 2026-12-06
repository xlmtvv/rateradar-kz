package kz.edu.kbtu.rateradar.fake

import kz.edu.kbtu.rateradar.domain.model.AuthResult
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository

class FakeAuthRepository(var result: AuthResult = AuthResult.Success) : AuthRepository {
    var signInCalls = 0
        private set

    override var isSignedIn = false
        private set

    override val currentUserEmail: String? = null

    override suspend fun signIn(email: String, password: String): AuthResult {
        signInCalls++
        isSignedIn = result == AuthResult.Success
        return result
    }

    override suspend fun signUp(email: String, password: String): AuthResult = signIn(email, password)

    override fun signOut() {
        isSignedIn = false
    }
}
