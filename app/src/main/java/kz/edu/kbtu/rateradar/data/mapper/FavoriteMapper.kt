package kz.edu.kbtu.rateradar.data.mapper

import com.google.firebase.firestore.DocumentSnapshot
import kz.edu.kbtu.rateradar.domain.model.Favorite

// Field names of a document users/{uid}/favorites/{officeId} in Firestore.
const val FIELD_NAME = "name"
const val FIELD_ADDRESS = "address"
const val FIELD_NOTE = "note"

/** Firestore document → domain model. The document id is the office id. */
fun DocumentSnapshot.toFavorite(): Favorite = Favorite(
    officeId = id,
    name = getString(FIELD_NAME).orEmpty(),
    address = getString(FIELD_ADDRESS).orEmpty(),
    note = getString(FIELD_NOTE).orEmpty(),
)

fun Favorite.toDocument(): Map<String, String> = mapOf(
    FIELD_NAME to name,
    FIELD_ADDRESS to address,
    FIELD_NOTE to note,
)
