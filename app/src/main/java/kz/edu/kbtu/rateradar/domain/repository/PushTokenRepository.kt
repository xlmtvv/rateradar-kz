package kz.edu.kbtu.rateradar.domain.repository

interface PushTokenRepository {
    suspend fun sync(uid: String)
    suspend fun save(uid: String, token: String)
}
