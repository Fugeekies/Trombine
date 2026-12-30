package io.github.fugeekies.trombine.domain.drawing

/**
 * One flat shape, as an SVG path moved by ([dx], [dy]). Colours are 0xRRGGBB, null when there is none.
 * [clip] is another path, moved the same way, that hides what sticks out.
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
)

/** Shapes from back to front, on a 200 × 400 sheet with the feet at the bottom. */
data class Drawing(val shapes: List<Shape>, val headY: Float) {
    /** Part of the sheet to show: left, top, width, height. */
    data class Frame(val x: Float, val y: Float, val width: Float, val height: Float)

    val full: Frame get() = Frame(0f, 0f, 200f, 400f)
    val bust: Frame get() = Frame(32f, headY - 87f, 136f, 145f)
}

/** Raised arm: [raise] from 0 (down) to 1 (up), [sway] moves the hand sideways. */
data class Pose(val raise: Float = 0f, val sway: Float = 0f)
