package kz.edu.kbtu.rateradar.domain.model

/** An office saved by the user, with a personal note. Stored in Firestore. */
data class Favorite(
    val officeId: String,
    val name: String,
    val address: String,
    val note: String = "",
)
