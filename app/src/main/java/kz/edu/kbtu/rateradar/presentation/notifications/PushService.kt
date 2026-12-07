package kz.edu.kbtu.rateradar.presentation.notifications

import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging

class PushService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Firebase.messaging.subscribeToTopic(RATES_TOPIC)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification ?: return
        showNotification(this, notification.title.orEmpty(), notification.body.orEmpty())
    }

    private companion object {
        const val RATES_TOPIC = "rates"
    }
}
