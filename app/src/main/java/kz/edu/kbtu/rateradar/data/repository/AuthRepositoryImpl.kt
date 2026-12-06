package kz.edu.kbtu.rateradar.data.repository

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await
import kz.edu.kbtu.rateradar.domain.model.AuthResult
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository

/** Firebase Auth keeps the session on the device, so the user stays signed in after a restart. */
class AuthRepositoryImpl(private val auth: FirebaseAuth) : AuthRepository {

    override val isSignedIn: Boolean
        get() = auth.currentUser != null

    override val currentUserEmail: String?
        get() = auth.currentUser?.email

    override suspend fun signIn(email: String, password: String): AuthResult = authenticate {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String): AuthResult = authenticate {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override fun signOut() {
        auth.signOut()
    }

    // The weak password exception extends the invalid credentials exception, so it is caught first.
    private suspend fun authenticate(action: suspend () -> Unit): AuthResult =
        try {
            action()
            AuthResult.Success
        } catch (e: FirebaseAuthWeakPasswordException) {
            AuthResult.WeakPassword
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.EmailAlreadyUsed
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.WrongCredentials
        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.WrongCredentials
        } catch (e: FirebaseNetworkException) {
            AuthResult.NoConnection
        } catch (e: FirebaseException) {
            AuthResult.UnknownError
        }
}
