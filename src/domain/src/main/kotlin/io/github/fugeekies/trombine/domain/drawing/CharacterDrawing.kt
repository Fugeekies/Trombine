package io.github.fugeekies.trombine.domain.drawing

import io.github.fugeekies.trombine.domain.Beard
import io.github.fugeekies.trombine.domain.Bottom
import io.github.fugeekies.trombine.domain.Face
import io.github.fugeekies.trombine.domain.Glasses
import io.github.fugeekies.trombine.domain.Hair
import io.github.fugeekies.trombine.domain.Headwear
import io.github.fugeekies.trombine.domain.Look
import io.github.fugeekies.trombine.domain.Mark
import io.github.fugeekies.trombine.domain.Mouth
import io.github.fugeekies.trombine.domain.SkinTone
import io.github.fugeekies.trombine.domain.Top

private const val CENTER = 100f

/** Port of docs/design/mockups/avatar.js: same shapes, same numbers. */
fun drawCharacter(look: Look, pose: Pose = Pose()): Drawing = CharacterDrawing(look, pose).draw()

private class CharacterDrawing(private val look: Look, private val pose: Pose) {
    private val skin = look.skin.rgb
    private val skinShade = dark(skin, .16f)
    private val hairColor = look.hairColor.rgb
    private val topColor = look.topColor.rgb
    private val hatColor = look.headwearColor.rgb

    // Height only stretches the legs and the torso: the head keeps its size.
    private val tall = (look.height - 145) / 55f
    private val broad = look.build / 100f
    private val legs = 80 + tall * 46
    private val torso = 82 + tall * 18
    private val hip = 388 - legs
    private val shoulder = hip - torso
    private val headY = shoulder - 42
    private val shoulderHalf = 29 + broad * 17
    private val waistHalf = 23 + broad * 33
    private val legWidth = 19 + broad * 11
    private val legX = 10 + broad * 8
    private val armWidth = 15 + broad * 8

    private val veiled = look.headwear == Headwear.VEIL
    private val dress = look.top == Top.DRESS
    private val longSleeves = look.top != Top.TSHIRT && !dress
    private val hemY = if (dress) hip + legs * .4f else hip + 6

    /** A hat sits on flat hair. */
    private val hair = when {
        veiled -> Hair.NONE
        look.headwear in setOf(Headwear.BEANIE, Headwear.CAP) && look.hair in setOf(Hair.QUIFF, Hair.BUN) -> Hair.SHORT
        else -> look.hair
    }

    fun draw(): Drawing {
        val shapes = buildList {
            add(Shape(ellipse(104f, 389f, 46 + broad * 20, 6f), INK, alpha = .16f))
            addAll(onHead(hairBehindBody()))
            addAll(leg(-1))
            addAll(leg(1))
            if (pose.raise == 0f) addAll(arm(1))
            addAll(arm(-1))
            addAll(body())
            add(line("M${p(0f, shoulder - 6)}V${n(shoulder + 5)}", skinShade, 20f))
            if (pose.raise != 0f) addAll(arm(1))
            addAll(onHead(hairBehindFace()))
            addAll(onHead(head()))
        }
        return Drawing(shapes, Drawing.Frame(0f, 0f, 200f, 400f), Drawing.Frame(32f, headY - 87f, 136f, 145f))
    }

    private fun onHead(shapes: List<Shape>) = shapes.map { it.copy(dx = CENTER, dy = headY) }

    private fun leg(side: Int): List<Shape> = buildList {
        val x = side * legX
        val color = when (look.bottom) {
            Bottom.JEANS -> 0x46619e
            Bottom.BLACK -> 0x33294f
            Bottom.SHORTS -> 0xd9a86c
        }
        add(line("M${p(x, hip)}L${p(x, 374f)}", skin, legWidth * .72f))
        if (!dress) {
            val end = if (look.bottom == Bottom.SHORTS) hip + legs * .36f else 372f
            add(line("M${p(x, hip)}L${p(x, end)}", if (side > 0) dark(color, .14f) else color, legWidth))
        }
        val (toe, heel) = if (side > 0) "10 7 10 16" to "1-10 1-16" else "1 10 1 16" to "9-10 10-16"
        add(Shape("M${p(x - 9, 372f)}h18c1 6 ${toe}h-29c0-9 ${heel}Z", INK))
    }

    private fun arm(side: Int): List<Shape> = buildList {
        val raise = if (side > 0) pose.raise else 0f
        val out = maxOf(shoulderHalf, waistHalf) + 7
        val startX = side * (shoulderHalf - 5)
        val startY = shoulder + 14
        val elbowX = side * (out + raise * 14)
        val elbowY = shoulder + torso * .52f - raise * torso * .1f
        val handX = side * (out - 2 + raise * (26 + pose.sway))
        val handY = hip + 6 - raise * (torso + 32)
        val color = if (side > 0) dark(topColor, .12f) else topColor
        val start = "M${p(startX, startY)}"
        val elbow = "L${p(elbowX, elbowY)}"
        add(line("$start${elbow}L${p(handX, handY)}", skin, armWidth * .74f))
        add(Shape(circle(CENTER + handX, handY, armWidth * .5f), skin))
        if (longSleeves) {
            val cuff = p(elbowX + (handX - elbowX) * .72f, elbowY + (handY - elbowY) * .72f)
            add(line("$start${elbow}L$cuff", color, armWidth))
        } else {
            add(line("${start}L${p((startX + elbowX) / 2 + side * 2, (startY + elbowY) / 2 + 4)}", color, armWidth + 1))
        }
    }

    private fun body(): List<Shape> = buildList {
        val s = shoulderHalf
        val w = waistHalf
        val h = if (dress) w + 16 else w
        val y = shoulder
        val middle = y + torso * .55f
        val outline = "M${p(-13f, y)}C${p(-s, y + 1)} ${p(-s - 3, y + 8)} ${p(-s - 1, y + 24)}" +
            "C${p(-w, middle)} ${p(-w, hip - 14)} ${p(-h, hemY)}Q${p(0f, hemY + 7)} ${p(h, hemY)}" +
            "C${p(w, hip - 14)} ${p(w, middle)} ${p(s + 1, y + 24)}C${p(s + 3, y + 8)} ${p(s, y + 1)} ${p(13f, y)}" +
            "Q${p(0f, y + 12)} ${p(-13f, y)}Z"
        val shade = dark(topColor, .2f)
        val light = mix(topColor, if (topColor == WHITE) 0x3d5af1 else WHITE, .75f)
        add(Shape(outline, topColor))
        when (look.top) {
            Top.STRIPES -> repeat(5) { add(Shape(rect(20f, y + 26 + it * 16, 160f, 7f), light, clip = outline)) }
            Top.HOODIE -> {
                add(Shape("M${p(-19f, hip - 30)}L${p(19f, hip - 30)}L${p(25f, hip - 8)}L${p(-25f, hip - 8)}Z", shade, clip = outline))
                add(line("M${p(-7f, y + 8)}V${n(y + 30)}M${p(7f, y + 8)}V${n(y + 26)}", light, 3f).copy(clip = outline))
            }
            Top.JACKET -> {
                val shirt = "M${p(-13f, y)}L${p(-9f, hemY + 8)}L${p(9f, hemY + 8)}L${p(13f, y)}Q${p(0f, y + 12)} ${p(-13f, y)}Z"
                add(Shape(shirt, WHITE, clip = outline))
                add(line("M${p(-13f, y)}L${p(-9f, hemY)}M${p(13f, y)}L${p(9f, hemY)}", shade, 4f).copy(clip = outline))
            }
            Top.TSHIRT, Top.DRESS -> Unit
        }
        // The light comes from the left.
        val shadow = "M${p(s * .5f, y - 4)}C${p(s * .75f, y + 40)} ${p(w * .6f, hip - 20)} ${p(w * .55f, hemY + 10)}H200V${n(y - 4)}Z"
        add(Shape(shadow, INK, alpha = .13f, clip = outline))
        if (look.top == Top.HOODIE) {
            add(Shape("M${p(-31f, y + 9)}C${p(-34f, y - 18)} ${p(34f, y - 18)} ${p(31f, y + 9)}Q${p(0f, y + 26)} ${p(-31f, y + 9)}Z", shade))
        }
    }

    private fun head(): List<Shape> = buildList {
        val face = FACES.getValue(look.face)
        if (!veiled) {
            add(Shape(circle(-38f, 4f, 8f), skin))
            add(Shape(circle(38f, 4f, 8f), skinShade))
        }
        add(Shape(face, skin))
        add(Shape("M16-50C32-20 32 22 4 50H60V-50Z", skinShade, alpha = .55f, clip = face))
        add(Shape(circle(-24f, 14f, 8f), 0xff5a4e, alpha = .22f, clip = face))
        add(Shape(circle(25f, 14f, 8f), 0xff5a4e, alpha = .22f, clip = face))
        when (look.beard) {
            Beard.NONE -> Unit
            Beard.MOUSTACHE -> add(Shape("M0 15C-6 10-16 13-19 21-11 22-4 21 0 18 4 21 11 22 19 21 16 13 6 10 0 15Z", hairColor))
            Beard.SHORT -> add(Shape("M-42-2C-34 8-28 15-18 15-8 10 8 10 18 15 28 15 34 8 42-2V60H-42Z", hairColor, clip = face))
            Beard.LONG -> add(Shape("M-39-2C-34 8-28 15-18 15-8 10 8 10 18 15 28 15 34 8 39-2 42 34 26 66 0 68-26 66-42 34-39-2Z", hairColor))
        }
        if (look.beard == Beard.SHORT || look.beard == Beard.LONG) add(Shape(ellipse(0f, 24f, 17f, 9f), skin))
        if (look.mark == Mark.FRECKLES) FRECKLES.forEach { (x, y) -> add(Shape(circle(x, y, 1.7f), 0xa4552a, alpha = .75f)) }
        if (look.mark == Mark.MOLE) add(Shape(circle(19f, 20f, 2.3f), 0x4a2a1c))
        listOf(-15f, 15f).forEach { x ->
            add(Shape(ellipse(x, 0f, 7.5f, 8.5f), WHITE))
            add(Shape(circle(x + .8f, 1f, 5.3f), look.eyes.rgb))
            add(Shape(circle(x + .8f, 1f, 2.7f), 0x1c1430))
            add(Shape(circle(x - 1.2f, -1.5f, 1.7f), WHITE))
        }
        add(line("M-22-14Q-15-19-8-15M8-15Q15-19 22-14", if (veiled) 0x4a2f24 else dark(hairColor, .25f), 3.6f))
        add(line("M-2 8Q1 15 5 11", dark(skin, .34f), 3f))
        addAll(mouth())
        addAll(hairOverForehead())
        if (look.mark == Mark.EARRINGS && !veiled) {
            add(Shape(circle(-39f, 15f, 4f), 0xffb81f))
            add(Shape(circle(39f, 15f, 4f), 0xffb81f))
        }
        addAll(glasses())
        addAll(headwear())
    }

    private fun mouth(): List<Shape> {
        // A dark line would vanish on the two darkest skins.
        val lips = if (look.skin >= SkinTone.BROWN) 0xdd7277 else 0x7a2436
        val down = if (look.beard == Beard.MOUSTACHE) 4 else 0
        return when (look.mouth) {
            Mouth.SMILE -> listOf(line("M-12 ${21 + down}Q0 ${33 + down} 12 ${21 + down}", lips, 3.6f))
            Mouth.SMIRK -> listOf(line("M-9 ${24 + down}Q4 ${29 + down} 13 ${19 + down}", lips, 3.6f))
            Mouth.CALM -> listOf(line("M-9 ${24 + down}H9", lips, 3.6f))
            Mouth.LAUGH -> listOf(
                Shape("M-14 ${19 + down}H14C13 ${34 + down}-13 ${34 + down}-14 ${19 + down}Z", 0x7a2436),
                Shape("M-11 ${19 + down}H11V${22.5f + down}Q0 ${25 + down}-11 ${22.5f + down}Z", WHITE),
                Shape("M-7 ${29 + down}Q0 ${25 + down} 7 ${29 + down} 0 ${32 + down}-7 ${29 + down}Z", 0xff7d86),
            )
        }
    }

    private fun glasses(): List<Shape> {
        val frame = line("M-3-1Q0-4 3-1M-29-2L-38-4M29-2L38-4", INK, 3f)
        val sides = listOf(-16f, 16f)
        fun lens(path: String) = Shape(path, WHITE, alpha = .18f)
        return when (look.glasses) {
            Glasses.NONE -> emptyList()
            Glasses.ROUND -> sides.map { circle(it, 1f, 13f) }.flatMap { listOf(lens(it), line(it, INK, 3f)) } + frame
            Glasses.SQUARE -> sides.map { roundRect(it - 13, -10f, 26f, 21f, 5f) }.flatMap { listOf(lens(it), line(it, INK, 3f)) } + frame
            Glasses.SUN -> sides.flatMap {
                val glass = "M${n(it - 14)}-9h28v8c0 16-28 16-28 0Z"
                listOf(Shape(glass, 0x2b2146), line(glass, INK, 3f), line("M${n(it - 7)}-5l-3 7", WHITE, 2.5f).copy(alpha = .6f))
            } + frame
        }
    }

    private fun headwear(): List<Shape> {
        val light = mix(hatColor, WHITE, .3f)
        return when (look.headwear) {
            Headwear.NONE -> emptyList()
            Headwear.BEANIE -> listOf(
                Shape("M-43-16C-46-52-24-68 0-68S46-52 43-16Z", hatColor),
                Shape("M12-66C32-60 44-44 43-16H26C28-38 24-56 12-66Z", dark(hatColor, .16f)),
                Shape(roundRect(-46f, -28f, 92f, 17f, 8f), light),
                Shape(circle(0f, -71f, 10f), light),
            )
            Headwear.CAP -> listOf(
                Shape("M-42-16C-45-50-24-62 0-62S45-50 42-16Z", hatColor),
                Shape("M-42-20C-20-28 20-28 42-20 60-18 68-12 66-7 40-14-10-16-42-13Z", dark(hatColor, .25f)),
            )
            Headwear.HEADBAND -> listOf(Shape("M-41-14C-36-28-20-36 0-36S36-28 41-14L42-25C34-42 18-48 0-48S-34-42-42-25Z", hatColor))
            // The inner contour turns the other way round, so that the face stays open whatever the fill rule.
            Headwear.VEIL -> listOf(
                Shape(
                    "M0-56C34-56 49-30 47 2 46 24 54 40 48 54 30 68-30 68-48 54-54 40-46 24-47 2-49-30-34-56 0-56Z" +
                        "M0-33C-22-33-33-20-32 2-31 24-16 38 0 38S31 24 32 2C33-20 22-33 0-33Z",
                    hatColor,
                ),
                Shape("M-44 44C-20 58 14 56 40 30 44 44 50 48 48 54 30 68-30 68-48 54Z", dark(hatColor, .16f)),
            )
        }
    }

    private fun hairBehindBody(): List<Shape> = when (hair) {
        Hair.AFRO -> listOf(Shape(circle(0f, -20f, 61f), dark(hairColor, .15f)))
        Hair.LONG -> listOf(Shape("M-45-14C-45-46-24-58 0-58S45-46 45-14C46 24 60 60 54 98 34 110-34 110-54 98-60 60-46 24-45-14Z", dark(hairColor, .14f)))
        Hair.LONG_CURLY -> {
            val color = dark(hairColor, .2f)
            listOf(Shape("M-46-14C-46-46-24-59 0-59S46-46 46-14L50 88H-50Z", color)) +
                bothSides(Triple(48f, 4f, 12f), Triple(53f, 24f, 13f), Triple(54f, 46f, 13f), Triple(52f, 68f, 13f), Triple(45f, 86f, 12f), Triple(30f, 94f, 12f), Triple(11f, 96f, 12f))
                    .map { (x, y, r) -> Shape(circle(x, y, r), color) }
        }
        else -> emptyList()
    }

    private fun hairBehindFace(): List<Shape> = when (hair) {
        Hair.CURLY -> curls(13f, hairColor, -38f to -6f, 38f to -6f, -41f to 10f, 41f to 10f)
        Hair.AFRO -> listOf(Shape(circle(0f, -21f, 57f), hairColor))
        Hair.BOB -> listOf(Shape("M-46-10C-46-46-24-58 0-58S46-46 46-10L49 38C38 47 28 45 24 38L-24 38C-28 45-38 47-49 38Z", dark(hairColor, .14f)))
        Hair.BUN -> listOf(Shape(circle(0f, -64f, 19f), hairColor), line("M-10-69C-4-76 6-76 11-70", mix(hairColor, WHITE, .22f), 3.5f))
        Hair.PONYTAIL -> listOf(Shape("M26-46C62-58 74-20 62 20 58 38 50 44 46 48 48 20 44-4 24-24Z", dark(hairColor, .1f)))
        // The ringlets that fall in front of the shoulders.
        Hair.LONG_CURLY -> {
            val ringlets = bothSides(Triple(43f, 4f, 11f), Triple(47f, 20f, 12f), Triple(49f, 37f, 12f), Triple(47f, 54f, 11.5f), Triple(44f, 69f, 10.5f), Triple(42f, 82f, 8.5f))
            val coils = ringlets.joinToString("") { (x, y, r) -> "M${n(x - r * .6f)} ${n(y - 1)}Q${n(x)} ${n(y + r * .8f)} ${n(x + r * .6f)} ${n(y - 1)}" }
            ringlets.map { (x, y, r) -> Shape(circle(x, y, r), hairColor) } + line(coils, dark(hairColor, .22f), 2.6f)
        }
        else -> emptyList()
    }

    private fun hairOverForehead(): List<Shape> = when (hair) {
        Hair.NONE -> emptyList()
        Hair.SHAVED -> listOf(Shape("M-39-4C-42-34-22-46 0-46S42-34 39-4C36-16 32-24 24-28 8-32-8-32-24-28-32-24-36-16-39-4Z", hairColor, alpha = .62f))
        Hair.SHORT -> listOf(Shape(CAP_HAIR, hairColor))
        Hair.QUIFF -> listOf(
            Shape("M-41 0C-46-26-40-40-28-46-26-66 4-78 34-68 28-64 27-60 29-57 43-48 45-26 41 0 38-14 34-22 28-27 10-24-14-24-30-30-37-20-39-10-41 0Z", hairColor),
            line("M-18-46C-8-60 10-66 25-63", mix(hairColor, WHITE, .22f), 4f),
        )
        Hair.CURLY -> curls(
            13f, hairColor,
            -34f to -26f, -20f to -40f, 0f to -46f, 20f to -40f, 34f to -26f, -10f to -32f,
            10f to -32f, -26f to -30f, 26f to -30f, 0f to -54f, -16f to -52f, 16f to -52f,
        ) + curls(5f, mix(hairColor, WHITE, .16f), -22f to -46f, 2f to -56f, 22f to -44f)
        Hair.AFRO -> listOf(Shape("M-38-2C-42-30-24-46 0-46S42-30 38-2C34-16 28-25 20-28 8-31-8-31-20-28-28-25-34-16-38-2Z", hairColor))
        Hair.BOB -> listOf(Shape("M-43 14C-50-38-28-59 0-59S50-38 43 14C41 4 40-6 37-15 14-11-14-11-37-15-40-6-41 4-43 14Z", hairColor))
        Hair.LONG, Hair.PONYTAIL -> listOf(Shape(PARTED_HAIR, hairColor))
        Hair.LONG_CURLY -> listOf(Shape(PARTED_HAIR, hairColor)) + curls(
            9f, hairColor,
            -41f to -8f, -39f to -24f, -29f to -38f, -15f to -47f, 1f to -50f, 17f to -47f, 30f to -38f, 39f to -24f, 41f to -8f,
        ) + line("M-31-37Q-26-46-17-48M-3-52Q6-55 14-49M-38-18Q-38-25-34-30", mix(hairColor, WHITE, .22f), 3f)
        Hair.BUN -> listOf(Shape(CAP_HAIR, hairColor), line("M-13-54Q0-48 13-54", 0xff5a4e, 5f))
        Hair.BRAIDS -> listOf(Shape(PARTED_HAIR, hairColor)) + listOf(-1, 1).flatMap { side ->
            List(5) { i ->
                Shape(ellipse(side * (43f + i % 2 * 2), 12f + i * 15, 10 - i * .7f, 10f), if (i % 2 == 1) dark(hairColor, .14f) else hairColor)
            } + Shape(roundRect(side * 44f - 7, 80f, 14f, 6f, 3f), 0xffb81f)
        }
    }

    private fun curls(radius: Float, color: Int, vararg centers: Pair<Float, Float>) =
        centers.map { (x, y) -> Shape(circle(x, y, radius), color) }

    /** Each circle (x, y, radius) on the left, then on the right. */
    private fun bothSides(vararg circles: Triple<Float, Float, Float>) = circles.flatMap { (x, y, r) -> listOf(Triple(-x, y, r), Triple(x, y, r)) }

    private fun p(x: Float, y: Float) = "${n(CENTER + x)} ${n(y)}"

    private companion object {
        val FACES = mapOf(
            Face.ROUND to "M0-41C25-41 39-24 39-1 39 25 22 41 0 41S-39 25-39-1C-39-24-25-41 0-41Z",
            Face.LONG to "M0-44C23-44 35-28 35-2 35 28 19 47 0 47S-35 28-35-2C-35-28-23-44 0-44Z",
            Face.SQUARE to "M0-41C27-41 38-28 38-4L36 20C34 35 20 42 0 42S-34 35-36 20L-38-4C-38-28-27-41 0-41Z",
            Face.HEART to "M0-41C27-41 40-26 39-5 37 18 15 44 0 44S-37 18-39-5C-40-26-27-41 0-41Z",
        )
        const val CAP_HAIR = "M-41 2C-47-40-26-58 2-58S47-40 41 2C39-10 36-19 30-26 12-16-12-18-29-28-36-20-39-10-41 2Z"
        const val PARTED_HAIR = "M-42 8C-49-38-28-58 0-58S49-38 42 8C39-12 26-26 4-36-6-24-34-18-42 8Z"
        val FRECKLES = listOf(-26f to 10f, -20f to 13f, -23f to 17f, 20f to 13f, 26f to 10f, 23f to 17f, -15f to 10f, 15f to 10f)
    }
}
