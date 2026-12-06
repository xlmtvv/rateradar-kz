package kz.edu.kbtu.rateradar.domain.model

/** The result of signing in or creating an account. */
sealed interface AuthResult {
    data object Success : AuthResult
    data object WrongCredentials : AuthResult
    data object EmailAlreadyUsed : AuthResult
    data object WeakPassword : AuthResult
    data object NoConnection : AuthResult
    data object UnknownError : AuthResult
}
