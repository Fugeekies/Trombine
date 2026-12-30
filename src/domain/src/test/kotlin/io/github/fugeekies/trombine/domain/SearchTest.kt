package io.github.fugeekies.trombine.domain

import kotlin.test.*

class SearchTest {
    private val yasmine = Friend("yasmine", "Yasmine", details = listOf(Detail(DetailKind.DISLIKES, "Arachides")))
    private val ines = Friend("ines", "Inès", "Nénette", look = Look(eyes = EyeColor.GREEN), details = listOf(Detail(DetailKind.ALLERGY, "Arachides"), Detail(DetailKind.HOBBY, "Escalade")))
    private val all = listOf(yasmine, ines)
    private fun find(q: String) = search(all, q) { if ((it as Look).eyes == EyeColor.GREEN) listOf("Yeux verts") else listOf("Yeux marron") }

    @Test fun `allergies come first`() = assertEquals(listOf("ines", "yasmine"), find("ARACHIDES").map { it.friend.id })
    @Test fun `accents and case do not matter`() = assertEquals(listOf(Match.InName), find("nenette").single().matches)
    @Test fun `looks can be searched`() = assertEquals(Match.InLook("Yeux verts"), find("yeux VERTS").single().matches.single())
    @Test fun `blank finds nobody`() = assertEquals(emptyList(), find("  "))
    @Test fun `unknown finds nobody`() = assertEquals(emptyList(), find("kiwi"))
    @Test fun `links can be searched by their name`() {
        val linked = all.link("ines", "yasmine", listOf(LinkKind.PARENT))
        val found = search(linked, "enfant", linkText = { if (it == LinkKind.CHILD) "Enfant" else "Parent" }) { emptyList() }.single()
        assertEquals("yasmine" to listOf(Match.InLink(Link("ines", LinkKind.CHILD))), found.friend.id to found.matches)
    }
}
