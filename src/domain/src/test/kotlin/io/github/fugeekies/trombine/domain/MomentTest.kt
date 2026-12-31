package io.github.fugeekies.trombine.domain

import kotlin.test.*

class MomentTest {
    private val friends = listOf(Friend("a"), Friend("b"), Friend("p", pet = PetLook()))
    private val trip = Moment("m", "Vacances", MomentDate(2019, season = Season.SUMMER))

    @Test fun `moments follow the order of time, the vaguest first`() {
        val dates = listOf(
            MomentDate(2018, 12, 31), MomentDate(2019), MomentDate(2019, 2), MomentDate(2019, season = Season.SPRING), MomentDate(2019, 5, 31),
            MomentDate(2019, season = Season.SUMMER), MomentDate(2019, 6, 1), MomentDate(2019, 7), MomentDate(2019, season = Season.AUTUMN),
            MomentDate(2019, 11, 30), MomentDate(2019, season = Season.WINTER), MomentDate(2020),
        )
        val moments = dates.mapIndexed { i, date -> Moment("$i", "", date) }
        assertEquals(moments, moments.reversed().inOrder())
        assertEquals(listOf("École", "Zoo"), listOf(Moment("z", "Zoo", MomentDate(2019)), Moment("e", "École", MomentDate(2019))).inOrder().map { it.title })
    }

    @Test fun `a date may be incomplete, never impossible`() {
        assertTrue(MomentDate.isValid(2020, 2, 29, null))
        assertFalse(MomentDate.isValid(2019, 2, 29, null))
        assertFalse(MomentDate.isValid(2019, 13, null, null))
        assertFalse(MomentDate.isValid(2019, null, 4, null))
        assertFalse(MomentDate.isValid(2019, 7, null, Season.SUMMER))
        assertFalse(MomentDate.isValid(19, null, null, null))
        assertFailsWith<IllegalArgumentException> { MomentDate(2019, 4, 31) }
    }

    @Test fun `a moment is on the sheet of everyone who was there`() {
        val shared = friends.withMoment(trip, listOf("a", "p"))
        assertEquals(listOf("a", "p"), shared.sharing("m").map { it.id })
        val changed = trip.copy(title = "Corse")
        val moved = shared.withMoment(changed, listOf("a", "b"))
        assertEquals(listOf(listOf(changed), listOf(changed), emptyList()), moved.map { it.moments })
        assertEquals(friends, moved.withoutMoment("m"))
    }

    @Test fun `deleting a sheet leaves the moment to the others`() {
        val left = friends.withMoment(trip, listOf("a", "b")).without("a")
        assertEquals(listOf("b"), left.sharing("m").map { it.id })
        assertEquals(listOf(trip), left.first().moments)
    }

    @Test fun `moments of a file are mended`() {
        val good = friends.withMoment(trip, listOf("a", "b"))
        assertEquals(good, good.withMendedMoments())
        val broken = listOf(Friend("a", moments = listOf(trip, trip.copy(title = "Double"))), Friend("b", moments = listOf(trip.copy(title = "Autre"))), friends[2])
        assertEquals(good, broken.withMendedMoments())
    }
}
