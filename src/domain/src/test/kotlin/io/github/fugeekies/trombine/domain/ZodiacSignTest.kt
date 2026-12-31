package io.github.fugeekies.trombine.domain

import io.github.fugeekies.trombine.domain.ZodiacSign.*
import java.time.LocalDate
import kotlin.test.*

class ZodiacSignTest {
    private fun sign(day: Int, month: Int, year: Int? = null) = ZodiacSign.of(Birthday(day, month, year))

    @Test fun `first and last day of each sign`() {
        val days = mapOf(
            ARIES to listOf(21 to 3, 19 to 4),
            TAURUS to listOf(20 to 4, 20 to 5),
            GEMINI to listOf(21 to 5, 20 to 6),
            CANCER to listOf(21 to 6, 22 to 7),
            LEO to listOf(23 to 7, 22 to 8),
            VIRGO to listOf(23 to 8, 22 to 9),
            LIBRA to listOf(23 to 9, 22 to 10),
            SCORPIO to listOf(23 to 10, 21 to 11),
            SAGITTARIUS to listOf(22 to 11, 21 to 12),
            CAPRICORN to listOf(22 to 12, 19 to 1),
            AQUARIUS to listOf(20 to 1, 18 to 2),
            PISCES to listOf(19 to 2, 20 to 3),
        )
        assertEquals(ZodiacSign.entries.toSet(), days.keys)
        for ((sign, ends) in days) for ((day, month) in ends) assertEquals(sign, sign(day, month), "$day/$month")
    }

    @Test fun `Capricorn goes on from 31 December to 1 January`() {
        assertEquals(CAPRICORN, sign(31, 12))
        assertEquals(CAPRICORN, sign(1, 1))
    }

    @Test fun `29 February is in Pisces, with or without a year`() {
        assertEquals(PISCES, sign(29, 2))
        assertEquals(PISCES, sign(29, 2, 2000))
    }

    @Test fun `the sign changes twelve times in a year`() {
        val year = generateSequence(LocalDate.of(2024, 1, 1)) { it.plusDays(1) }.takeWhile { it.year == 2024 }.map { sign(it.dayOfMonth, it.monthValue) }.toList()
        assertEquals(12, year.zipWithNext().count { (a, b) -> a != b })
    }
}
