package io.github.fugeekies.trombine.domain

import io.github.fugeekies.trombine.domain.LinkKind.*
import java.time.LocalDate
import kotlin.test.*

class MeTest {
    private val myself = Friend("me", "Camille", birthday = Birthday(30, 12), details = listOf(Detail(DetailKind.ALLERGY, "Kiwi")), me = true)
    private val everyone = listOf(Friend("a"), Friend("b"), Friend("p", pet = PetLook()), Friend("q", pet = PetLook()), myself)
    private fun List<Friend>.ids() = map { it.id }

    @Test fun `the user is apart from the others`() {
        assertEquals(myself, everyone.me)
        assertEquals(listOf("a", "b", "p", "q"), everyone.others().ids())
        assertNull(everyone.others().me)
    }

    @Test fun `the user is linked like anyone, from either sheet`() {
        val linked = everyone.link("me", "a", listOf(COUPLE))
        assertEquals(linked, everyone.link("a", "me", listOf(COUPLE)))
        assertEquals(listOf(Link("me", COUPLE)), linked.first().links)
        assertEquals(everyone.others(), linked.without("me"))
    }

    @Test fun `the animals of the user open the list, even shared with a friend`() {
        val home = everyone.link("p", "a", listOf(HUMAN)).link("q", "b", listOf(HUMAN)).link("q", "me", listOf(HUMAN))
        assertEquals(listOf("q", "a", "p", "b"), home.inListOrder().ids())
        assertEquals(listOf("a", "b", "p", "q"), everyone.inListOrder().ids())
        assertEquals(everyone.others(), everyone.others().inListOrder())
    }

    @Test fun `neither found by the search nor reminded of their own birthday`() {
        val today = LocalDate.of(2026, 12, 30)
        assertEquals(emptyList(), search(everyone, "kiwi") { emptyList() })
        assertEquals(emptyList(), search(everyone, "Camille") { emptyList() })
        assertEquals(emptyList(), remindersFor(everyone, null, today))
        assertEquals(1, remindersFor(listOf(myself.copy(me = false)), null, today).size)
    }

    @Test fun `there is a single user, and it is a person`() {
        val twice = listOf(Friend("p", pet = PetLook(), me = true), myself, Friend("b", "Léa", me = true)).withSingleMe()
        assertEquals(listOf(Friend("p", pet = PetLook()), myself, Friend("b", "Léa")), twice)
        assertEquals(everyone, everyone.withSingleMe())
    }
}
