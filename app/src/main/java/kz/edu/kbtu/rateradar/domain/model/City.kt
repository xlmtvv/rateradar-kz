package kz.edu.kbtu.rateradar.domain.model

/** Cities that the backend downloads from kurs.kz. [id] is the value used in JSON and settings. */
enum class City(val id: String) {
    ALMATY("almaty"),
    ASTANA("astana"),
    SHYMKENT("shymkent"),
    PAVLODAR("pavlodar");

    companion object {
        fun fromId(id: String?): City? = entries.find { it.id == id }
    }
}
