package kz.edu.kbtu.rateradar.domain.model

/** Everything the Offices screen uses to choose and order offices. */
data class OfficeFilter(
    val city: City,
    val currency: Currency,
    val sortOrder: SortOrder,
    val query: String = "",
    val userLocation: GeoPoint? = null,
)
