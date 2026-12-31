package io.github.fugeekies.trombine.domain

/** A choice saved in the friends file: [id] never changes once released, otherwise existing sheets lose their drawing. */
interface Option {
    val id: String
}

/** A colour choice, as 0xRRGGBB. */
interface ColorOption : Option {
    val rgb: Int
}

enum class SkinTone(override val id: String, override val rgb: Int) : ColorOption {
    PORCELAIN("porcelain", 0xffe0c8),
    LIGHT("light", 0xf7c9a3),
    GOLDEN("golden", 0xe5a877),
    TAN("tan", 0xc5834f),
    BROWN("brown", 0x96592f),
    DEEP("deep", 0x5f3820),
}

enum class HairColor(override val id: String, override val rgb: Int) : ColorOption {
    BLACK("black", 0x2a1d1a),
    BROWN("brown", 0x5b3420),
    CHESTNUT("chestnut", 0x935a2c),
    BLOND("blond", 0xd9a441),
    LIGHT_BLOND("light-blond", 0xf3d48b),
    RED("red", 0xc8472b),
    GREY("grey", 0xa9a6b3),
    PINK("pink", 0xff7eb0),
    BLUE("blue", 0x4e7bf2),
}

enum class EyeColor(override val id: String, override val rgb: Int) : ColorOption {
    BROWN("brown", 0x5b3420),
    HAZEL("hazel", 0xa8743a),
    GREEN("green", 0x3f8f5b),
    BLUE("blue", 0x3f86d1),
    GREY("grey", 0x7b8794),
}

enum class ClothColor(override val id: String, override val rgb: Int) : ColorOption {
    CORAL("coral", 0xff5a4e),
    BLUE("blue", 0x3d5af1),
    YELLOW("yellow", 0xffb81f),
    GREEN("green", 0x1f9d74),
    PURPLE("purple", 0x8a5cf0),
    WHITE("white", 0xffffff),
    PINK("pink", 0xff9ec0),
    NIGHT("night", 0x3a3357),
}

enum class Face(override val id: String) : Option { ROUND("round"), LONG("long"), SQUARE("square"), HEART("heart") }

enum class Hair(override val id: String) : Option {
    NONE("none"), SHAVED("shaved"), SHORT("short"), QUIFF("quiff"), CURLY("curly"), AFRO("afro"),
    BOB("bob"), LONG("long"), LONG_CURLY("long-curly"), BUN("bun"), PONYTAIL("ponytail"), BRAIDS("braids"),
}

enum class Mouth(override val id: String) : Option { SMILE("smile"), LAUGH("laugh"), SMIRK("smirk"), CALM("calm") }

enum class Beard(override val id: String) : Option { NONE("none"), MOUSTACHE("moustache"), SHORT("short"), LONG("long") }

enum class Mark(override val id: String) : Option { NONE("none"), FRECKLES("freckles"), MOLE("mole"), EARRINGS("earrings") }

enum class Glasses(override val id: String) : Option { NONE("none"), ROUND("round"), SQUARE("square"), SUN("sun") }

enum class Headwear(override val id: String) : Option {
    NONE("none"), BEANIE("beanie"), CAP("cap"), HEADBAND("headband"), VEIL("veil"),
}

enum class Top(override val id: String) : Option {
    TSHIRT("tshirt"), STRIPES("stripes"), HOODIE("hoodie"), JACKET("jacket"), DRESS("dress"),
}

enum class Bottom(override val id: String) : Option { JEANS("jeans"), BLACK("black"), SHORTS("shorts") }

/** What an editor draws: a person ([Look]) or an animal ([PetLook]). */
sealed interface Portrait

/** Everything the character editor lets you choose. */
data class Look(
    val skin: SkinTone = SkinTone.LIGHT,
    val face: Face = Face.ROUND,
    val hair: Hair = Hair.SHORT,
    val hairColor: HairColor = HairColor.BROWN,
    val eyes: EyeColor = EyeColor.BROWN,
    val mouth: Mouth = Mouth.SMILE,
    val beard: Beard = Beard.NONE,
    val mark: Mark = Mark.NONE,
    val glasses: Glasses = Glasses.NONE,
    val headwear: Headwear = Headwear.NONE,
    val headwearColor: ClothColor = ClothColor.CORAL,
    val top: Top = Top.TSHIRT,
    val topColor: ClothColor = ClothColor.BLUE,
    val bottom: Bottom = Bottom.JEANS,
    /** In centimetres, within [HEIGHTS]. */
    val height: Int = 172,
    /** From 0 (slim) to 100 (broad). */
    val build: Int = 35,
) : Portrait {
    companion object {
        val HEIGHTS = 145..200
        val BUILDS = 0..100

        /** The dice: any combination, but a bare head seven times out of ten, so that the hair shows. */
        fun random(random: kotlin.random.Random): Look = Look(
            skin = SkinTone.entries.random(random),
            face = Face.entries.random(random),
            hair = Hair.entries.random(random),
            hairColor = HairColor.entries.random(random),
            eyes = EyeColor.entries.random(random),
            mouth = Mouth.entries.random(random),
            beard = Beard.entries.random(random),
            mark = Mark.entries.random(random),
            glasses = Glasses.entries.random(random),
            headwear = if (random.nextInt(10) < 7) Headwear.NONE else Headwear.entries.random(random),
            headwearColor = ClothColor.entries.random(random),
            top = Top.entries.random(random),
            topColor = ClothColor.entries.random(random),
            bottom = Bottom.entries.random(random),
            height = HEIGHTS.random(random),
            build = BUILDS.random(random),
        )
    }
}
