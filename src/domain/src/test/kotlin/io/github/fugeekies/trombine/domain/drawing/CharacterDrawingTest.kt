package io.github.fugeekies.trombine.domain.drawing

import io.github.fugeekies.trombine.domain.*
import kotlin.random.Random
import kotlin.test.*

class CharacterDrawingTest {
    private val valid = Regex("[MLHVCSQAZhvcalz0-9 .\\-]+")

    @Test fun `any combination gives clean paths inside the sheet`() {
        val random = Random(7)
        repeat(500) {
            val look = Look.random(random)
            val drawing = drawCharacter(look, Pose(random.nextFloat(), 0f))
            drawing.shapes.forEach { shape ->
                assertTrue(valid.matches(shape.path), "$look: ${shape.path}")
                assertTrue(shape.fill != null || shape.stroke != null)
            }
            assertTrue(drawing.bust.y > -27, "The head leaves the sheet: $look")
        }
    }

    @Test fun `every option changes the drawing`() {
        fun <T> distinct(options: List<T>, look: (T) -> Look) =
            assertEquals(options.size, options.map { drawCharacter(look(it)) }.distinct().size, options.toString())
        val base = Look(headwear = Headwear.BEANIE)
        distinct(SkinTone.entries) { Look(skin = it) }
        distinct(Face.entries) { Look(face = it) }
        distinct(Hair.entries) { Look(hair = it) }
        distinct(HairColor.entries) { Look(hairColor = it) }
        distinct(EyeColor.entries) { Look(eyes = it) }
        distinct(Mouth.entries) { Look(mouth = it) }
        distinct(Beard.entries) { Look(beard = it) }
        distinct(Mark.entries) { Look(mark = it) }
        distinct(Glasses.entries) { Look(glasses = it) }
        distinct(Headwear.entries) { Look(headwear = it) }
        distinct(ClothColor.entries) { base.copy(headwearColor = it) }
        distinct(Top.entries) { Look(top = it) }
        distinct(ClothColor.entries) { Look(topColor = it) }
        distinct(Bottom.entries) { Look(bottom = it) }
        distinct(listOf(145, 172, 200)) { Look(height = it) }
        distinct(listOf(0, 50, 100)) { Look(build = it) }
    }
}
