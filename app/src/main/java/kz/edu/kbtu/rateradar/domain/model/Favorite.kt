package kz.edu.kbtu.rateradar.domain.model

data class Favorite(
    val officeId: String,
    val name: String,
    val address: String,
    val note: String = "",
)
