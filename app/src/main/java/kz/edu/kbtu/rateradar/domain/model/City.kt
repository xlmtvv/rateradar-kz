package kz.edu.kbtu.rateradar.domain.model

enum class City(val id: String) {
    ALMATY("almaty"),
    ASTANA("astana"),
    SHYMKENT("shymkent"),
    PAVLODAR("pavlodar");

    companion object {
        fun fromId(id: String?): City? = entries.find { it.id == id }
    }
}
