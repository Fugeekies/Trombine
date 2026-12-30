package io.github.fugeekies.trombine.domain

import java.time.LocalDate
import kotlin.test.*

class BirthdayTest {
    private val today = LocalDate.of(2026, 12, 30)
    private fun friend(id: String, b: Birthday?) = Friend(id, birthday = b)

    @Test fun `next birthday crosses the year and gives the age`() =
        assertEquals(NextBirthday(LocalDate.of(2027, 1, 5), 6, 31), Birthday(5, 1, 1996).next(today))

    @Test fun `today counts as the birthday`() = assertEquals(0, Birthday(30, 12).next(today).inDays)

    @Test fun `no age without a year or before the first birthday`() {
        assertNull(Birthday(5, 1).next(today).age)
        assertNull(Birthday(31, 12, 2026).next(today).age)
    }

    @Test fun `29 February falls on the 28th in other years`() {
        assertEquals(LocalDate.of(2027, 2, 28), Birthday(29, 2, 2000).next(today).date)
        assertEquals(LocalDate.of(2028, 2, 29), Birthday(29, 2, 2000).next(LocalDate.of(2027, 3, 1)).date)
    }

    @Test fun `impossible dates are refused`() {
        assertFalse(Birthday.isValid(31, 4, null))
        assertFalse(Birthday.isValid(29, 2, 2023))
        assertTrue(Birthday.isValid(29, 2, null))
        assertFailsWith<IllegalArgumentException> { Birthday(0, 1) }
    }

    @Test fun `friends without a birthday come last`() {
        val list = listOf(friend("none", null), friend("june", Birthday(1, 6)), friend("january", Birthday(5, 1)))
        assertEquals(listOf("january", "june", "none"), list.byNextBirthday(today).map { it.id })
    }

    @Test fun `reminders come a week before and on the day`() {
        val list = listOf(friend("week", Birthday(6, 1)), friend("today", Birthday(30, 12)), friend("six", Birthday(5, 1)))
        assertEquals(listOf("today", "week"), remindersFor(list, today.minusDays(1), today).map { it.friend.id })
        assertEquals(listOf("today", "week"), remindersFor(list, null, today).map { it.friend.id })
    }

    @Test fun `a reminder skipped by the phone comes late, and never twice a day`() {
        val list = listOf(friend("six", Birthday(5, 1)))
        assertEquals(1, remindersFor(list, today.minusDays(2), today).size)
        assertEquals(0, remindersFor(list, today, today).size)
    }
}
