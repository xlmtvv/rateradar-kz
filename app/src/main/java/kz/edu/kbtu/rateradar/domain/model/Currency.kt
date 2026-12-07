package kz.edu.kbtu.rateradar.domain.model

enum class Currency {
    USD, EUR, RUB, CNY, GBP, KGS;

    companion object {
        fun fromCode(code: String?): Currency? = entries.find { it.name == code }
    }
}
