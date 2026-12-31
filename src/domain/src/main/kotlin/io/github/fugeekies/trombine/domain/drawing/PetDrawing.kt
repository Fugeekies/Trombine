package io.github.fugeekies.trombine.domain.drawing

import io.github.fugeekies.trombine.domain.ClothColor
import io.github.fugeekies.trombine.domain.Coat
import io.github.fugeekies.trombine.domain.FurColor
import io.github.fugeekies.trombine.domain.FurLength
import io.github.fugeekies.trombine.domain.PetEars
import io.github.fugeekies.trombine.domain.PetEyeColor
import io.github.fugeekies.trombine.domain.PetLook
import io.github.fugeekies.trombine.domain.PetMouth
import io.github.fugeekies.trombine.domain.PetMuzzle
import io.github.fugeekies.trombine.domain.PetWear
import io.github.fugeekies.trombine.domain.Species

private const val CENTER = 100f

/** Where the paws stand. */
private const val GROUND = 226f

/** Port of docs/design/mockups/pets.js: same shapes, same numbers. */
fun drawPet(look: PetLook): Drawing = PetDrawing(look).draw()

/** What does not change within a species: outline of the head and its height, half width of the body, eyes. */
private class Anatomy(val head: String, val headY: Float, val halfWidth: Float, val eyeX: Float, val eyeY: Float)

private val ANATOMY = mapOf(
    Species.DOG to Anatomy("M0-43C25-43 41-28 41-5 41 20 26 41 0 41S-41 20-41-5C-41-28-25-43 0-43Z", 82f, 34f, 16f, -6f),
    Species.CAT to Anatomy("M0-39C25-39 43-24 43 0 43 23 25 37 0 37S-43 23-43 0C-43-24-25-39 0-39Z", 86f, 29f, 18f, -3f),
    Species.RABBIT to Anatomy("M0-39C22-39 35-24 36-2 37 22 23 38 0 38S-37 22-36-2C-35-24-22-39 0-39Z", 102f, 31f, 19f, -4f),
    Species.HAMSTER to Anatomy("M0-38C22-38 36-26 40-6 50 6 48 36 24 40 10 43-10 43-24 40-48 36-50 6-40-6-36-26-22-38 0-38Z", 118f, 46f, 17f, -8f),
    Species.GUINEA_PIG to Anatomy("M0-42C24-42 40-30 42-6 44 22 28 42 0 42S-44 22-42-6C-40-30-24-42 0-42Z", 124f, 54f, 23f, -7f),
)

private class PetDrawing(private val look: PetLook) {
    private val species = look.species
    private val anatomy = ANATOMY.getValue(species)
    private val headY = anatomy.headY

    /** Hamsters and guinea pigs sit in a ball, without a neck or front legs. */
    private val ball = species == Species.HAMSTER || species == Species.GUINEA_PIG
    private val long = look.fur == FurLength.LONG
    private val fur = look.furColor.rgb
    private val furShade = dark(fur, .16f)
    private val second = look.secondColor.rgb
    private val mask = look.coat == Coat.MASK
    private val flat = look.muzzle == PetMuzzle.FLAT && PetMuzzle.FLAT in species.muzzles
    private val light = if (look.coat.hasSecondColor && look.coat != Coat.PATCHES && !mask) second
    else mix(fur, WHITE, if (look.furColor == FurColor.BLACK) .2f else .42f)

    /** Paws and belly in the second colour. */
    private val socks = look.coat == Coat.BIB || look.coat == Coat.BLAZE
    private val wearColor = look.wearColor.rgb

    private val w = anatomy.halfWidth + look.build / 100f * if (ball) 10 else 16
    private val hw = w + if (ball) 4 else 13
    private val top = headY + if (ball) 14 else 24
    private val eyeX = if (!flat) anatomy.eyeX else if (species == Species.DOG) 20f else 19f
    private val eyeY = if (!flat) anatomy.eyeY else if (species == Species.DOG) -4f else 0f

    fun draw(): Drawing {
        val ground = Shape(ellipse(106f, GROUND + 1, hw + 16, 7f), INK, alpha = .16f)
        val animal = body() + feet() + ruff() + wear() + head().map { it.copy(dx = CENTER, dy = headY) }
        // The animal grows from the ground: the sheet shrinks around it instead.
        val scale = (if (ball) .62f else .8f) + look.size / 100f * if (ball) .22f else .32f
        val full = Drawing.Frame(CENTER - 114 / scale, GROUND - 232 / scale, 236 / scale, 244 / scale)
        val tallEars = species == Species.RABBIT && look.ears != PetEars.FLOPPY
        return Drawing(listOf(ground) + tail() + animal, full, Drawing.Frame(CENTER - 73, headY - if (tallEars) 103 else 88, 146f, 156f), animal)
    }

    private fun tail(): List<Shape> {
        val g = GROUND
        return when (species) {
            Species.DOG -> {
                val width = if (long) 21f else 12f
                listOf(line("M${p(hw - 8, g - 18)}C${p(hw + 26, g - 18)} ${p(hw + 32, g - 44)} ${p(hw + 22, g - 66)}", furShade, width)) +
                    if (look.coat == Coat.BLAZE) listOf(line("M${p(hw + 26, g - 54)}L${p(hw + 22, g - 66)}", second, width)) else emptyList()
            }
            Species.CAT -> listOf(
                line(
                    "M${p(hw - 10, g - 12)}C${p(hw + 38, g - 8)} ${p(hw + 36, g - 48)} ${p(hw + 20, g - 60)}C${p(hw + 8, g - 72)} ${p(hw + 18, g - 92)} ${p(hw + 30, g - 88)}",
                    furShade, if (long) 20f else 11f,
                ),
            )
            Species.RABBIT -> listOf(Shape(circle(CENTER + hw + 3, g - 24, 13f), if (look.coat.hasSecondColor) second else light))
            Species.HAMSTER, Species.GUINEA_PIG -> emptyList()
        }
    }

    private fun body(): List<Shape> = buildList {
        val g = GROUND
        val outline = if (ball) {
            "M${p(-w * .62f, top)}C${p(-w - 14, top + 14)} ${p(-w - 14, g - 2)} ${p(-w * .6f, g - 2)}H${n(CENTER + w * .6f)}" +
                "C${p(w + 14, g - 2)} ${p(w + 14, top + 14)} ${p(w * .62f, top)}Z"
        } else {
            "M${p(-w * .7f, top)}C${p(-w - 2, top + 26)} ${p(-w, g - 58)} ${p(-hw, g - 34)}C${p(-hw - 7, g - 12)} ${p(-hw + 2, g - 2)} ${p(-hw + 18, g - 2)}" +
                "H${n(CENTER + hw - 18)}C${p(hw - 2, g - 2)} ${p(hw + 7, g - 12)} ${p(hw, g - 34)}C${p(w, g - 58)} ${p(w + 2, top + 26)} ${p(w * .7f, top)}Z"
        }
        fun mark(path: String, color: Int, alpha: Float = 1f) = add(Shape(path, color, alpha = alpha, clip = outline))
        if (long) {
            add(Shape(locks(-1), fur))
            add(Shape(locks(1), furShade))
        }
        add(Shape(outline, fur))
        if (socks || ball && look.coat != Coat.PATCHES) {
            mark(ellipse(CENTER, top + if (ball) 46 else 36, w * if (ball) .72f else .6f, if (ball) 44f else 40f), light)
        }
        if (look.coat == Coat.STRIPES) repeat(3) { i ->
            val y = top + 30 + i * 17
            listOf(-1, 1).forEach { q ->
                add(line("M${p(q * (w + 16), y)}Q${p(q * (w - 4), y + 6)} ${p(q * (w - 14), y + 1)}", dark(fur, .42f), 6f).copy(clip = outline))
            }
        }
        if (look.coat == Coat.PATCHES) {
            mark(ellipse(CENTER - w * .8f, top + 44, 17f, 22f), second)
            mark(ellipse(CENTER + w * .75f, top + if (ball) 26 else 58, 19f, 17f), second)
        }
        if (long) {
            val strands = listOf(-.72f to .3f, -.8f to .52f, -.66f to .7f, .7f to .34f, .8f to .55f, .68f to .72f)
                .joinToString("") { (x, y) -> "M${p(x * w, top + y * (g - top))}q${if (x < 0) -4 else 4} 7 ${if (x < 0) -1 else 1} 14" }
            add(line(strands, dark(fur, .24f), 2.4f).copy(clip = outline))
        }
        // The light comes from the left.
        mark("M${p(w * .5f, top - 6)}C${p(w * .8f, top + 40)} ${p(w * .8f, g - 40)} ${p(w * .7f, g + 4)}H220V${n(top - 6)}Z", INK, .12f)
    }

    /** Long fur: the locks that stick out along one side of the body, drawn behind it. */
    private fun locks(side: Int): String {
        val height = GROUND - top
        // Where the outline of the body passes, from the neck to the ground.
        val edge = if (ball) listOf(.16f to w * .8f + 6.7f, .345f to w * .88f + 9.6f, .55f to w * .9f + 10.5f, .75f to w * .88f + 9.6f, .9f to w * .8f + 6.7f)
        else listOf(.08f to w * .82f, .21f to w * .97f, .34f to w, .47f to w + 1, .6f to hw - 6, .73f to hw + 1, .86f to hw + 3)
        val points = edge.map { (y, x) -> x to top + y * height }
        fun low(y: Float) = minOf(y, GROUND - 1)
        val (x0, y0) = points.first()
        return "M${p(side * (x0 - 14), y0 - 8)}L${p(side * (x0 - 2), y0 - 5)}" + points.mapIndexed { i, (x, y) ->
            val (nextX, nextY) = points.getOrNull(i + 1) ?: (x - 6 to y + 14)
            "Q${p(side * (x + 9), low(y + 5))} ${p(side * (x + 11), low(y + 20))}Q${p(side * (x + 5), low(y + 14))} ${p(side * (nextX - 1), low(nextY - 1))}"
        }.joinToString("") + "L${p(side * (x0 - 14), GROUND - 8)}Z"
    }

    private fun feet(): List<Shape> = buildList {
        val g = GROUND
        val sides = listOf(-1, 1)
        if (ball) {
            sides.forEach { add(Shape(ellipse(CENTER + it * w * .42f, g - 1, 12f, 6f), PINK)) }
            if (species == Species.HAMSTER) sides.forEach { add(Shape(ellipse(CENTER + it * 13, top + 34, 7f, 6f), PINK)) }
            else sides.forEach { add(Shape(ellipse(CENTER + it * 19, g - 3, 10f, 6f), dark(PINK, .06f))) }
            return@buildList
        }
        val sock = if (socks) second else fur
        sides.forEach { q ->
            add(Shape(ellipse(CENTER + q * (hw - 9), g - 7, if (species == Species.RABBIT) 21f else 17f, 9f), if (q > 0) dark(sock, .14f) else sock))
        }
        val apart = 9 + look.build * .05f
        listOf(1, -1).forEach { q ->
            val x = q * apart
            val paw = "C${p(x - 13, g + 2)} ${p(x + 13, g + 2)} ${p(x + 9.5f, g - 12)}"
            add(
                Shape(
                    "M${p(x - 9, g - 54)}L${p(x - 9.5f, g - 12)}${paw}L${p(x + 9, g - 54)}C${p(x + 9, g - 68)} ${p(x - 9, g - 68)} ${p(x - 9, g - 54)}Z",
                    if (q > 0) dark(fur, .11f) else fur,
                ),
            )
            if (socks) add(Shape("M${p(x - 9.5f, g - 22)}V${n(g - 12)}${paw}V${n(g - 22)}Z", if (q > 0) dark(sock, .1f) else sock))
            add(line("M${p(x - 4, g - 7)}v5M${p(x + 4, g - 7)}v5", dark(sock, .4f), 2f))
            if (long) add(
                Shape(
                    "M${p(x - 9, g - 36)}L${p(x - 12, g - 13)}L${p(x - 6, g - 18)}L${p(x - 1, g - 11)}L${p(x + 4, g - 18)}L${p(x + 11, g - 13)}L${p(x + 9, g - 36)}Z",
                    if (q > 0) dark(sock, .11f) else sock,
                ),
            )
        }
    }

    /** The thick fur of the chest. */
    private fun ruff(): List<Shape> = if (!long) emptyList() else listOf(
        Shape(
            "M${p(-w * .8f, top + 2)}C${p(-w * .9f, top + 20)} ${p(-18f, top + 26)} ${p(-15f, top + 40)}L${p(-5f, top + 34)}L${p(0f, top + 50)}" +
                "L${p(6f, top + 34)}L${p(15f, top + 40)}C${p(18f, top + 26)} ${p(w * .9f, top + 20)} ${p(w * .8f, top + 2)}Z",
            light,
        ),
    )

    private fun wear(): List<Shape> {
        val y = headY + if (ball) 40 else 37
        val x = w * if (ball) .74f else .82f
        return when (look.wear) {
            PetWear.NONE -> emptyList()
            PetWear.COLLAR -> listOf(
                line("M${p(-x, y - 8)}Q${p(0f, y + 12)} ${p(x, y - 8)}", wearColor, 9f),
                Shape(circle(CENTER, y + 11, 8f), 0xffb81f),
                Shape(circle(CENTER, y + 11, 3f), 0xd98a00),
            )
            PetWear.BANDANA -> listOf(
                Shape("M${p(-x - 3, y - 13)}Q${p(0f, y + 6)} ${p(x + 3, y - 13)}L${p(x, y - 2)}Q${p(12f, y + 14)} ${p(0f, y + 32)}Q${p(-12f, y + 14)} ${p(-x, y - 2)}Z", wearColor),
            ) + listOf(-12f to 6f, 10f to 7f, -1f to 16f).map { (dotX, dotY) ->
                Shape(circle(CENTER + dotX, y + dotY, 2.4f), if (look.wearColor == ClothColor.WHITE) 0xff5a4e else WHITE)
            }
            PetWear.BOW -> listOf(
                Shape("M100 ${n(y + 5)}L78 ${n(y - 6)}V${n(y + 16)}ZM100 ${n(y + 5)}L122 ${n(y - 6)}V${n(y + 16)}Z", wearColor, wearColor, 5f),
                Shape(circle(CENTER, y + 5, 6f), dark(wearColor, .2f)),
            )
        }
    }

    private fun head(): List<Shape> = buildList {
        val outline = anatomy.head
        val ears = listOf(-1, 1).map(::ears)
        ears.forEach { addAll(it.behind) }
        if (long) listOf(-1, 1).forEach {
            add(Shape("M34-14C44-6 50 2 56 4 50 8 50 12 54 19 46 19 44 23 45 30 36 29 24 34 16 32Z", if (it > 0) furShade else fur, mirrored = it < 0))
        }
        add(Shape(outline, fur))
        when (look.coat) {
            Coat.BLAZE -> add(Shape("M-5-46H5C6-20 16-4 24 10 24 30 12 46 0 46S-24 30-24 10C-16-4-6-20-5-46Z", second, clip = outline))
            Coat.PATCHES -> add(Shape("M4-46H50V14C34 18 20 12 10 2 4-8 2-30 4-46Z", second, clip = outline))
            Coat.STRIPES -> add(line("M0-40V-25M-11-38L-9-27M11-38L9-27M-42 2L-31 5M-41 12L-31 13M42 2L31 5M41 12L31 13", dark(fur, .42f), 5f).copy(clip = outline))
            Coat.MASK -> add(Shape(if (species == Species.DOG) ellipse(0f, 14f, 31f, 27f) else ellipse(0f, 14f, 27f, 24f), second, clip = outline))
            Coat.PLAIN, Coat.BIB -> Unit
        }
        add(Shape("M18-50C34-20 34 22 6 50H60V-50Z", INK, alpha = .1f, clip = outline))
        if (long) add(Shape("M-14-36C-14-48-6-54 0-57 0-52 4-52 9-55 9-48 14-46 15-36Z", if (look.coat == Coat.BLAZE) second else fur))
        muzzle().forEach { add(Shape(it, if (mask) second else light)) }
        if (species != Species.DOG) {
            val whiskers = mix(fur, if (look.furColor == FurColor.BLACK) WHITE else INK, .45f)
            listOf(-1, 1).forEach { add(line("M${it * 22} 13L${it * 47} 8M${it * 22} 18L${it * 47} 20", whiskers, 1.8f)) }
        }
        addAll(eye(-eyeX))
        addAll(eye(eyeX))
        addAll(noseAndMouth())
        ears.forEach { addAll(it.front) }
    }

    private fun muzzle(): List<String> = when (species) {
        Species.DOG -> if (flat) listOf(ellipse(0f, 8f, 19f, 13f), ellipse(-12f, 17f, 17f, 14f), ellipse(12f, 17f, 17f, 14f)) else listOf(ellipse(0f, 17f, 23f, 18f))
        Species.CAT -> if (flat) listOf(ellipse(0f, 5f, 11f, 8f), ellipse(-9f, 12f, 14f, 11f), ellipse(9f, 12f, 14f, 11f)) else listOf(ellipse(-8f, 15f, 12f, 10f), ellipse(8f, 15f, 12f, 10f))
        Species.RABBIT -> listOf(ellipse(-7f, 16f, 11f, 10f), ellipse(7f, 16f, 11f, 10f))
        Species.HAMSTER -> listOf(ellipse(-24f, 20f, 22f, 17f), ellipse(24f, 20f, 22f, 17f), ellipse(0f, 18f, 16f, 12f))
        Species.GUINEA_PIG -> listOf(ellipse(0f, 20f, 21f, 17f))
    }

    private fun eye(x: Float): List<Shape> {
        val y = eyeY
        val black = 0x1c1430
        if (ball && look.eyes == PetEyeColor.BLACK) return listOf(Shape(ellipse(x, y, 6.5f, 7.5f), black), Shape(circle(x - 2, y - 2.5f, 2.2f), WHITE))
        return listOf(
            Shape(ellipse(x, y, 8f, 9f), WHITE),
            Shape(circle(x + .8f, y + 1, 6.3f), look.eyes.rgb),
            Shape(if (species == Species.CAT) ellipse(x + .8f, y + 1, 2.2f, 5f) else circle(x + .8f, y + 1, 3.4f), black),
            Shape(circle(x - 1.5f, y - 2, 2f), WHITE),
        )
    }

    private fun noseAndMouth(): List<Shape> = buildList {
        val dog = species == Species.DOG
        // A dark line would vanish on a black muzzle.
        val around = if (look.coat.hasSecondColor && look.coat != Coat.PATCHES) look.secondColor else look.furColor
        val lips = if (around == FurColor.BLACK) 0xe9c9cf else 0x7a2436
        val black = if (look.furColor == FurColor.WHITE) 0x4a3a44 else INK
        // Folds above a nose set between the eyes.
        val fold = when {
            mask -> dark(second, .35f)
            look.coat == Coat.BLAZE -> dark(second, .25f)
            else -> dark(fur, .3f)
        }
        if (flat && dog) {
            add(line("M-13-3Q-9-11 0-11 9-11 13-3M-8-21Q0-26 8-21", fold, 2.6f))
            add(Shape("M-8 0C-8-4 8-4 8 0 8 5 3 7 0 7S-8 5-8 0Z", black))
            add(Shape(ellipse(-3f, -.5f, 2.6f, 1.3f), WHITE, alpha = .5f))
            add(line("M0 7V14", lips, 2.6f))
        } else if (flat) {
            add(line("M-7-3Q0-8 7-3", fold, 2f))
            add(Shape("M-4.5 0C-4.5-2 4.5-2 4.5 0 4.5 3 1 5 0 5S-4.5 3-4.5 0Z", 0xe0707a))
            add(line("M0 5V11", lips, 2.2f))
        } else if (dog) {
            add(Shape("M-9 3C-9-1 9-1 9 3 9 9 3 13 0 13S-9 9-9 3Z", black))
            add(Shape(ellipse(-3f, 3.5f, 3f, 1.6f), WHITE, alpha = .5f))
        } else {
            add(Shape("M-5 6C-5 4 5 4 5 6 5 9 1 12 0 12S-5 9-5 6Z", 0xe0707a))
        }
        val y = if (dog) (if (flat) 11 else 16) else if (flat) 9 else 15
        val smile = line("M-11 ${y + 4}Q-6 ${y + 11} 0 ${y + 3}Q6 ${y + 11} 11 ${y + 4}", lips, 3f)
        when (look.mouth) {
            PetMouth.HAPPY -> {
                add(smile)
                if (species == Species.RABBIT) add(Shape("M-4 ${y + 5}h8v6q-4 2-8 0Z", WHITE, lips, 1f))
            }
            PetMouth.TONGUE -> {
                add(Shape("M-6 ${y + 7}H6V${y + 15}C6 ${y + 23}-6 ${y + 23}-6 ${y + 15}Z", 0xff7d86))
                add(line("M0 ${y + 9}v6", 0xd9545f, 2f))
                add(smile)
            }
            PetMouth.CALM -> add(line("M0 ${y - 2}v5M-6 ${y + 6}Q0 ${y + 3} 6 ${y + 6}", lips, 3f))
        }
    }

    private class Ear(val behind: List<Shape> = emptyList(), val front: List<Shape> = emptyList())

    /** The ear on one [side]: some are behind the head, others fall over it. */
    private fun ears(side: Int): Ear {
        val color = if (mask || look.coat == Coat.PATCHES && side > 0) second else fur
        val outer = if (side > 0) dark(color, .16f) else color
        val inner = mix(fur, 0xf08f98, .6f)
        fun shapes(vararg paths: Pair<String, Int>) = paths.map { (path, fill) -> Shape(path, fill, mirrored = side < 0) }
        val style = look.ears.takeIf { it in species.ears } ?: species.ears.first()
        return when (species) {
            Species.DOG -> when (style) {
                PetEars.UPRIGHT -> Ear(shapes("M12-36C16-58 28-76 38-74 48-72 50-40 41-16Z" to outer, "M22-40C25-54 31-63 36-62 41-60 42-40 37-26Z" to inner))
                PetEars.FOLDED -> Ear(front = shapes("M14-39C20-58 40-60 46-50 54-38 58-24 52-20 44-17 40-26 36-24 28-30 20-34 14-39Z" to outer))
                else -> Ear(front = shapes("M22-39C42-44 57-30 58-6 59 14 52 27 43 25 34 23 36 6 34-8 32-20 26-28 22-39Z" to outer))
            }
            Species.CAT -> when (style) {
                PetEars.FOLDED -> Ear(front = shapes("M9-37L30-55C36-57 44-50 45-42L43-17C38-15 32-19 28-24Z" to outer))
                PetEars.TUFTED -> Ear(
                    shapes(
                        "M8-34L33-74C36-80 40-78 40-71L43-10Z" to outer, "M20-37L33-60 37-24Z" to inner,
                        "M18-34C26-40 28-48 29-54 31-44 35-38 37-24Z" to mix(color, WHITE, .55f),
                    ),
                )
                else -> Ear(shapes("M8-34L31-69C34-73 38-72 39-67L43-10Z" to outer, "M20-37L32-56 36-24Z" to inner))
            }
            Species.RABBIT -> when {
                style == PetEars.FLOPPY -> Ear(front = shapes("M16-36C34-50 55-36 57-8 58 18 54 40 44 41 33 41 34 18 32-2 31-16 24-26 16-36Z" to outer))
                style == PetEars.ONE_FOLDED && side > 0 -> Ear(
                    shapes(
                        "M4-34C2-56 6-74 18-80 32-84 52-74 58-56 60-48 52-46 46-50 38-56 32-54 28-28Z" to outer,
                        "M18-79C32-84 52-74 58-56 60-48 52-46 46-50 40-62 30-72 18-79Z" to inner,
                    ),
                )
                else -> Ear(shapes("M4-34C0-66 6-101 19-101 33-101 35-62 27-28Z" to outer, "M12-40C10-66 13-90 19-90 26-90 27-62 22-38Z" to inner))
            }
            Species.HAMSTER -> Ear(shapes(circle(29f, -34f, 14f) to outer, circle(30f, -33f, 8f) to inner))
            Species.GUINEA_PIG -> Ear(shapes("M26-34C40-46 60-36 60-18 60-6 50-4 40-10Z" to outer, "M34-30C44-36 54-30 54-19 54-12 48-12 42-15Z" to inner))
        }
    }

    private fun p(x: Float, y: Float) = "${n(CENTER + x)} ${n(y)}"

    private companion object {
        const val PINK = 0xf2a0a4
    }
}
