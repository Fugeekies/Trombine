package io.github.fugeekies.trombine.domain

import java.time.YearMonth

/** [startMonth] places a season among the months: a winter belongs to the year of its December. */
enum class Season(override val id: String, val startMonth: Int) : Option {
    SPRING("spring", 3), SUMMER("summer", 6), AUTUMN("autumn", 9), WINTER("winter", 12),
}

/** A date as well as it is remembered: a day, a month, a season, or only a year. */
data class MomentDate(val year: Int, val month: Int? = null, val day: Int? = null, val season: Season? = null) : Comparable<MomentDate> {
    init {
        require(isValid(year, month, day, season)) { "Invalid date $day/$month/$year $season" }
    }

    /** The vaguest comes first: "2019", then "June 2019", then "1 June 2019". */
    override fun compareTo(other: MomentDate): Int = compareValuesBy(this, other, { it.year }, { it.month ?: it.season?.startMonth ?: 0 }, { it.day ?: 0 })

    companion object {
        val YEARS = 1900..2100

        /** A day needs its month, and a season replaces both. */
        fun isValid(year: Int, month: Int?, day: Int?, season: Season?): Boolean = when {
            year !in YEARS -> false
            season != null -> month == null && day == null
            month == null -> day == null
            else -> month in 1..12 && (day == null || day in 1..YearMonth.of(year, month).lengthOfMonth())
        }
    }
}

/** Something lived together. The same one, with the same [id], is on the sheet of everyone who was there. */
data class Moment(val id: String, val title: String, val date: MomentDate)

/** In the order of time, then of the alphabet. */
fun List<Moment>.inOrder(): List<Moment> = sortedWith(compareBy({ it.date }, { normalize(it.title) }))

/** Everyone who was there. */
fun List<Friend>.sharing(momentId: String): List<Friend> = filter { friend -> friend.moments.any { it.id == momentId } }

/** Writes [moment] on the sheets of [friendIds], and only there: new or changed, it is the same everywhere. */
fun List<Friend>.withMoment(moment: Moment, friendIds: Collection<String>): List<Friend> = map { friend ->
    val known = friend.moments.any { it.id == moment.id }
    when {
        friend.id !in friendIds -> if (known) friend.withoutMoment(moment.id) else friend
        known -> friend.copy(moments = friend.moments.map { if (it.id == moment.id) moment else it })
        else -> friend.copy(moments = friend.moments + moment)
    }
}

/** Takes a moment off every sheet. */
fun List<Friend>.withoutMoment(id: String): List<Friend> = map { it.withoutMoment(id) }

private fun Friend.withoutMoment(id: String) = copy(moments = moments.filter { it.id != id })

/** Friends read from a file someone may have edited: when two sheets tell a moment differently, the first in the list is right. */
fun List<Friend>.withMendedMoments(): List<Friend> {
    val first = flatMap { it.moments }.asReversed().associateBy { it.id }
    return map { friend -> friend.copy(moments = friend.moments.distinctBy { it.id }.map { first.getValue(it.id) }) }
}
