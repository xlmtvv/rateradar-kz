package kz.edu.kbtu.rateradar.domain.repository

interface AnalyticsRepository {
    fun screen(name: String)
    fun favoriteAdded(city: String)
    fun favoritePinned(pinned: Boolean)
}
