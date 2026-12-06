package kz.edu.kbtu.rateradar.presentation.navigation

/** String routes of all screens. */
object Routes {
    const val AUTH = "auth"
    const val OFFICES = "offices"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"

    const val OFFICE_ID = "officeId"
    const val OFFICE_DETAILS = "office/{$OFFICE_ID}"

    fun officeDetails(officeId: String): String = "office/$officeId"
}
