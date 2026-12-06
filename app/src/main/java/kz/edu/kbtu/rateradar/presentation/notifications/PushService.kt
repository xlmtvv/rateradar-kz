package kz.edu.kbtu.rateradar.presentation.notifications

import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging

/**
 * Receives push messages from Firebase Cloud Messaging, for example sent from the Firebase console
 * to the "rates" topic. When the app is in the background, Android shows the notification itself;
 * this service shows it when the app is open.
 */
class PushService : FirebaseMessagingService() {

    /** Called when this install gets a new FCM token. The device then joins the "rates" topic. */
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
