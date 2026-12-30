package io.github.fugeekies.trombine.domain.drawing

import io.github.fugeekies.trombine.domain.Look
import io.github.fugeekies.trombine.domain.PetLook
import io.github.fugeekies.trombine.domain.Portrait

/**
 * One flat shape, as an SVG path moved by ([dx], [dy]). Colours are 0xRRGGBB, null when there is none.
 * [mirrored] turns the path over, left to right, around its own origin. [clip] is another path, moved the same way, that hides what sticks out.
 */
data class Shape(
    val path: String,
    val fill: Int? = null,
    val stroke: Int? = null,
    val strokeWidth: Float = 0f,
    val alpha: Float = 1f,
    val dx: Float = 0f,
    val dy: Float = 0f,
    val clip: String? = null,
    val mirrored: Boolean = false,
)

/**
 * Shapes from back to front. [full] and [bust] are the parts of the sheet to show; a character stands on 200 × 400, feet at the bottom.
 * [bustShapes] leaves out what a bust would cut badly.
 */
data class Drawing(val shapes: List<Shape>, val full: Frame, val bust: Frame, val bustShapes: List<Shape> = shapes) {
    data class Frame(val x: Float, val y: Float, val width: Float, val height: Float)
}

/** Any portrait. Animals do not take a pose. */
fun draw(portrait: Portrait, pose: Pose = Pose()): Drawing = when (portrait) {
    is Look -> drawCharacter(portrait, pose)
    is PetLook -> drawPet(portrait)
}

/** Raised arm: [raise] from 0 (down) to 1 (up), [sway] moves the hand sideways. */
data class Pose(val raise: Float = 0f, val sway: Float = 0f)
