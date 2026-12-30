package io.github.fugeekies.trombine.domain

import io.github.fugeekies.trombine.domain.LinkKind.*
import kotlin.test.*

class LinkTest {
    private val friends = listOf(Friend("a"), Friend("b"), Friend("c"))
    private fun List<Friend>.links(id: String) = single { it.id == id }.links

    @Test fun `every kind has a way back`() = LinkKind.entries.forEach {
        assertEquals(it, it.inverse.inverse)
        assertEquals(it.group, it.inverse.group)
    }

    @Test fun `a parent on one sheet is a child on the other`() {
        val linked = friends.link("a", "b", listOf(PARENT))
        assertEquals(listOf(Link("b", PARENT)), linked.links("a"))
        assertEquals(listOf(Link("a", CHILD)), linked.links("b"))
        assertEquals(emptyList(), linked.links("c"))
    }

    @Test fun `family and relation go together, one of each`() {
        val linked = friends.link("a", "b", listOf(SIBLING, CLOSE_FRIENDS, COUSIN))
        assertEquals(listOf(Link("a", SIBLING), Link("a", CLOSE_FRIENDS)), linked.links("b"))
    }

    @Test fun `changing then removing a link changes both sheets`() {
        val linked = friends.link("a", "c", listOf(COUPLE)).link("a", "b", listOf(ACQUAINTANCES))
        assertEquals(listOf(Link("a", GRANDPARENT)), linked.link("b", "a", listOf(GRANDPARENT)).links("b"))
        assertEquals(friends.link("a", "c", listOf(COUPLE)), linked.link("b", "a", emptyList()))
    }

    @Test fun `nobody is linked to themselves or to a stranger`() {
        assertEquals(friends, friends.link("a", "a", listOf(COUSIN)))
        assertEquals(friends, friends.link("a", "z", listOf(COUSIN)))
    }

    @Test fun `deleting a friend deletes their links`() =
        assertEquals(listOf(Friend("b"), Friend("c")), friends.link("a", "b", listOf(COUPLE)).without("a"))

    @Test fun `links of a file are mended`() {
        val good = friends.link("a", "b", listOf(UNCLE_AUNT, CLOSE_FRIENDS)).link("c", "b", listOf(COUSIN))
        assertEquals(good, good.withMendedLinks())
        val oneSided = listOf(Friend("a", links = listOf(Link("b", PARENT), Link("a", COUPLE), Link("z", COUSIN))), Friend("b"))
        assertEquals(listOf(Friend("a"), Friend("b")).link("a", "b", listOf(PARENT)), oneSided.withMendedLinks())
        val contradiction = listOf(Friend("a", links = listOf(Link("b", PARENT))), Friend("b", links = listOf(Link("a", PARENT))))
        assertEquals(listOf(Friend("a"), Friend("b")).link("a", "b", listOf(PARENT)), contradiction.withMendedLinks())
    }

    private val pet = Friend("p", pet = PetLook())
    private val home = friends + pet + Friend("q", pet = PetLook())

    @Test fun `an animal lives with people, and nothing else`() {
        val linked = home.link("p", "a", listOf(HUMAN, COUSIN))
        assertEquals(listOf(Link("a", HUMAN)), linked.links("p"))
        assertEquals(listOf(Link("p", PET)), linked.links("a"))
        assertEquals(linked, home.link("a", "p", listOf(PET)))
        assertEquals(home, home.link("p", "q", LinkKind.entries))
        assertEquals(home, home.link("a", "b", listOf(HUMAN, PET)))
        val broken = listOf(Friend("a", links = listOf(Link("p", COUSIN), Link("b", PET))), Friend("b"), pet)
        assertEquals(listOf(Friend("a"), Friend("b"), pet), broken.withMendedLinks())
        assertEquals(linked, linked.withMendedLinks())
    }

    @Test fun `an animal comes after the first person it lives with`() {
        val stray = home.link("p", "b", listOf(HUMAN)).link("p", "a", listOf(HUMAN))
        assertEquals(listOf("a", "b", "p", "c", "q"), stray.petsBesideTheirHuman().map { it.id })
        assertEquals(home, home.petsBesideTheirHuman())
    }
}
