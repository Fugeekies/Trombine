package io.github.fugeekies.trombine.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** A day and a month; the year is often unknown between friends. */
data class Birthday(val day: Int, val month: Int, val year: Int? = null) {
    init {
        require(isValid(day, month, year)) { "Invalid birthday $day/$month/$year" }
    }

    /** The first birthday on or after [today]. */
    fun next(today: LocalDate): NextBirthday {
        val date = inYear(today.year).takeUnless { it < today } ?: inYear(today.year + 1)
        return NextBirthday(date, ChronoUnit.DAYS.between(today, date).toInt(), year?.let { date.year - it }?.takeIf { it > 0 })
    }

    /** 29 February is celebrated on the 28th in the other years. */
    private fun inYear(year: Int): LocalDate =
        LocalDate.of(year, month, minOf(day, YearMonth.of(year, month).lengthOfMonth()))

    companion object {
        /** Without a year, 29 February is accepted. */
        fun isValid(day: Int, month: Int, year: Int?): Boolean =
            month in 1..12 && (year == null || year in 1900..2100) &&
                day in 1..YearMonth.of(year ?: 2000, month).lengthOfMonth()
    }
}

/** [age] is the age reached that day, null when the year of birth is unknown. */
data class NextBirthday(val date: LocalDate, val inDays: Int, val age: Int?)

/** Nearest birthday first, then the friends without one, in their own order. */
fun List<Friend>.byNextBirthday(today: LocalDate): List<Friend> =
    sortedBy { it.birthday?.next(today)?.inDays ?: Int.MAX_VALUE }

data class Reminder(val friend: Friend, val birthday: NextBirthday)

/** Days before a birthday when the first reminder comes, in time to find a present. */
const val EARLY_REMINDER_DAYS = 7

/**
 * Reminders to show on [today]: a week before the birthday, then the day itself. When the phone skipped some days since
 * [lastCheck], the early reminder still comes, late, as long as the birthday is ahead.
 * Nobody needs to be reminded of their own.
 */
fun remindersFor(friends: List<Friend>, lastCheck: LocalDate?, today: LocalDate): List<Reminder> {
    if (lastCheck != null && lastCheck >= today) return emptyList()
    val skipped = lastCheck?.let { ChronoUnit.DAYS.between(it, today).toInt() - 1 } ?: 0
    return friends.others().mapNotNull { friend ->
        val next = friend.birthday?.next(today) ?: return@mapNotNull null
        val early = next.inDays in maxOf(1, EARLY_REMINDER_DAYS - skipped)..EARLY_REMINDER_DAYS
        if (early || next.inDays == 0) Reminder(friend, next) else null
    }.sortedBy { it.birthday.inDays }
}
