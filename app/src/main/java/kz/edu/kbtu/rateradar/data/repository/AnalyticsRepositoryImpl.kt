package kz.edu.kbtu.rateradar.data.repository

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import kz.edu.kbtu.rateradar.domain.repository.AnalyticsRepository

class AnalyticsRepositoryImpl(private val analytics: FirebaseAnalytics) : AnalyticsRepository {
    override fun screen(name: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, name)
        }
    }

    override fun favoriteAdded(city: String) {
        analytics.logEvent("favorite_added") { param("office_city", city) }
    }

    override fun favoritePinned(pinned: Boolean) {
        analytics.logEvent("favorite_pinned") { param("pinned", if (pinned) 1L else 0L) }
    }
}
