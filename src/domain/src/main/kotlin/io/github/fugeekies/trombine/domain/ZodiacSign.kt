package io.github.fugeekies.trombine.domain

/**
 * The western zodiac signs, in the order of the year, each with its usual first day. The sun really changes sign a day
 * earlier or later in some years: these fixed dates are the ones of the horoscopes, and need no year of birth.
 */
enum class ZodiacSign(private val month: Int, private val day: Int) {
    AQUARIUS(1, 20),
    PISCES(2, 19),
    ARIES(3, 21),
    TAURUS(4, 20),
    GEMINI(5, 21),
    CANCER(6, 21),
    LEO(7, 23),
    VIRGO(8, 23),
    LIBRA(9, 23),
    SCORPIO(10, 23),
    SAGITTARIUS(11, 22),
    CAPRICORN(12, 22);

    companion object {
        /** The first days of January still belong to Capricorn, begun in December. */
        fun of(birthday: Birthday): ZodiacSign =
            entries.lastOrNull { birthday.month > it.month || (birthday.month == it.month && birthday.day >= it.day) } ?: CAPRICORN
    }
}
