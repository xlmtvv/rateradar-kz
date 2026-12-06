package kz.edu.kbtu.rateradar.domain.model

enum class SortOrder {
    /** The office that pays the most for your currency comes first. */
    BEST_BUY,

    /** The office that sells currency for the lowest price comes first. */
    BEST_SELL,

    /** The closest office comes first. Needs the user's location. */
    NEAREST,
}
