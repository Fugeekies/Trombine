package io.github.fugeekies.trombine.domain.drawing

import io.github.fugeekies.trombine.domain.*
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PetDrawingTest {
    private val valid = Regex("[MLHVCSQAZhvcqalz0-9 .\\-]+")

    @Test fun `any combination gives clean paths`() {
        val random = Random(7)
        repeat(500) {
            val look = PetLook.random(random)
            assertTrue(look.ears in look.species.ears, "$look")
            drawPet(look).shapes.forEach { shape ->
                assertTrue(valid.matches(shape.path), "$look: ${shape.path}")
                assertTrue(shape.fill != null || shape.stroke != null)
            }
        }
    }

    @Test fun `every option changes the drawing`() {
        fun <T> distinct(options: List<T>, look: (T) -> PetLook) =
            assertEquals(options.size, options.map { drawPet(look(it)) }.distinct().size, options.toString())
        distinct(Species.entries) { PetLook(it) }
        Species.entries.forEach { species ->
            distinct(species.ears) { PetLook(species, it) }
            distinct(Coat.entries) { PetLook(species, coat = it) }
            distinct(FurLength.entries) { PetLook(species, fur = it) }
            distinct(FurColor.entries) { PetLook(species, furColor = it) }
            distinct(FurColor.entries) { PetLook(species, coat = Coat.PATCHES, secondColor = it) }
            distinct(PetEyeColor.entries) { PetLook(species, eyes = it) }
            distinct(PetMouth.entries) { PetLook(species, mouth = it) }
            distinct(PetWear.entries) { PetLook(species, wear = it) }
            distinct(ClothColor.entries) { PetLook(species, wear = PetWear.BANDANA, wearColor = it) }
            distinct(listOf(0, 50, 100)) { PetLook(species, size = it) }
            distinct(listOf(0, 50, 100)) { PetLook(species, build = it) }
        }
    }

    @Test fun `another species keeps the ears it can have`() {
        assertEquals(PetEars.FOLDED, PetLook(Species.DOG, PetEars.FOLDED).of(Species.CAT).ears)
        assertEquals(PetEars.ROUND, PetLook(Species.CAT, PetEars.TUFTED).of(Species.HAMSTER).ears)
    }
}
