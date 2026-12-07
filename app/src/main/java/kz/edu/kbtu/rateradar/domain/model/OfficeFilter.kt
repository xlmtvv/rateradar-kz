package kz.edu.kbtu.rateradar.domain.model

data class OfficeFilter(
    val city: City,
    val currency: Currency,
    val sortOrder: SortOrder,
    val query: String = "",
    val userLocation: GeoPoint? = null,
)
