package io.github.fugeekies.trombine.domain.drawing

import kotlin.math.roundToInt

internal const val INK = 0x221a3d
internal const val WHITE = 0xffffff

/** Two decimals at most: never an exponent, which path parsers read differently. */
internal fun n(value: Float): String = ((value * 100).roundToInt() / 100f).toString().removeSuffix(".0")

internal fun line(path: String, color: Int, width: Float) = Shape(path, stroke = color, strokeWidth = width)

internal fun circle(x: Float, y: Float, r: Float) = ellipse(x, y, r, r)

internal fun ellipse(x: Float, y: Float, rx: Float, ry: Float) =
    "M${n(x - rx)} ${n(y)}A${n(rx)} ${n(ry)} 0 1 1 ${n(x + rx)} ${n(y)}A${n(rx)} ${n(ry)} 0 1 1 ${n(x - rx)} ${n(y)}Z"

internal fun rect(x: Float, y: Float, w: Float, h: Float) = "M${n(x)} ${n(y)}h${n(w)}v${n(h)}h${n(-w)}Z"

internal fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${n(x + r)} ${n(y)}h${n(w - 2 * r)}a${n(r)} ${n(r)} 0 0 1 ${n(r)} ${n(r)}v${n(h - 2 * r)}a${n(r)} ${n(r)} 0 0 1 ${n(-r)} ${n(r)}" +
        "h${n(2 * r - w)}a${n(r)} ${n(r)} 0 0 1 ${n(-r)} ${n(-r)}v${n(2 * r - h)}a${n(r)} ${n(r)} 0 0 1 ${n(r)} ${n(-r)}Z"

internal fun dark(color: Int, amount: Float) = mix(color, 0x2b1450, amount)

internal fun mix(from: Int, to: Int, amount: Float): Int = listOf(16, 8, 0).fold(0) { color, shift ->
    val a = from shr shift and 0xff
    val b = to shr shift and 0xff
    color or ((a * (1 - amount) + b * amount).roundToInt() shl shift)
}
