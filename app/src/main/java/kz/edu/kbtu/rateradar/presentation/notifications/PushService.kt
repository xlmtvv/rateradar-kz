package kz.edu.kbtu.rateradar.presentation.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository
import kz.edu.kbtu.rateradar.domain.repository.PushTokenRepository
import org.koin.android.ext.android.inject

class PushService : FirebaseMessagingService() {
    private val auth: AuthRepository by inject()
    private val tokens: PushTokenRepository by inject()

    override fun onNewToken(token: String) {
        val uid = auth.currentUserId ?: return
        // Firebase runs this callback on a worker thread.
        try {
            runBlocking { withTimeout(8_000) { tokens.save(uid, token) } }
        } catch (e: Exception) {
            Log.w("RateRadarPush", "Could not sync the refreshed token", e)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        showNotification(this, title, body, 2)
    }
}
