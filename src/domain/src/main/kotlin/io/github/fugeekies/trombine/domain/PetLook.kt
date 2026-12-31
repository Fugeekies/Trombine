package io.github.fugeekies.trombine.domain

enum class PetEars(override val id: String) : Option {
    FLOPPY("floppy"), UPRIGHT("upright"), FOLDED("folded"), POINTED("pointed"), TUFTED("tufted"), ONE_FOLDED("one-folded"),
    ROUND("round"), PETAL("petal"),
}

/** [FLAT] for pugs, bulldogs or Persian cats. */
enum class PetMuzzle(override val id: String) : Option { CLASSIC("classic"), FLAT("flat") }

/** [ears] and [muzzles] are the ones the animal can have, the usual one first. */
enum class Species(override val id: String, val ears: List<PetEars>, val muzzles: List<PetMuzzle> = listOf(PetMuzzle.CLASSIC)) : Option {
    DOG("dog", listOf(PetEars.FLOPPY, PetEars.UPRIGHT, PetEars.FOLDED), PetMuzzle.entries),
    CAT("cat", listOf(PetEars.POINTED, PetEars.FOLDED, PetEars.TUFTED), PetMuzzle.entries),
    RABBIT("rabbit", listOf(PetEars.UPRIGHT, PetEars.FLOPPY, PetEars.ONE_FOLDED)),
    HAMSTER("hamster", listOf(PetEars.ROUND)),
    GUINEA_PIG("guinea-pig", listOf(PetEars.PETAL)),
}

enum class Coat(override val id: String) : Option {
    PLAIN("plain"), BIB("bib"), BLAZE("blaze"), PATCHES("patches"), STRIPES("stripes"), MASK("mask");

    val hasSecondColor: Boolean get() = this != PLAIN && this != STRIPES
}

enum class FurLength(override val id: String) : Option { SHORT("short"), LONG("long") }

enum class FurColor(override val id: String, override val rgb: Int) : ColorOption {
    BLACK("black", 0x3b3444),
    CHOCOLATE("chocolate", 0x6b4226),
    BROWN("brown", 0xa8672f),
    GINGER("ginger", 0xd9793a),
    GOLDEN("golden", 0xe8b46a),
    CREAM("cream", 0xf4dfba),
    GREY("grey", 0xa5a2ad),
    WHITE("white", 0xfffaf2),
}

enum class PetEyeColor(override val id: String, override val rgb: Int) : ColorOption {
    BROWN("brown", 0x5b3420),
    AMBER("amber", 0xd99a2b),
    GREEN("green", 0x3f8f5b),
    BLUE("blue", 0x3f86d1),
    BLACK("black", 0x2a2036),
}

enum class PetMouth(override val id: String) : Option { HAPPY("happy"), TONGUE("tongue"), CALM("calm") }

enum class PetWear(override val id: String) : Option { NONE("none"), COLLAR("collar"), BANDANA("bandana"), BOW("bow") }

/** Everything the editor lets you choose for an animal. */
data class PetLook(
    val species: Species = Species.DOG,
    val ears: PetEars = species.ears.first(),
    val coat: Coat = Coat.PLAIN,
    val fur: FurLength = FurLength.SHORT,
    val furColor: FurColor = FurColor.BROWN,
    val secondColor: FurColor = FurColor.WHITE,
    val eyes: PetEyeColor = PetEyeColor.BROWN,
    val mouth: PetMouth = PetMouth.HAPPY,
    val wear: PetWear = PetWear.NONE,
    val wearColor: ClothColor = ClothColor.CORAL,
    /** From 0 (small) to 100 (big), for its species. */
    val size: Int = 50,
    /** From 0 (slim) to 100 (round). */
    val build: Int = 40,
    val muzzle: PetMuzzle = PetMuzzle.CLASSIC,
) : Portrait {
    /** The same animal in another species, with ears and a muzzle that exist there. */
    fun of(other: Species): PetLook = copy(
        species = other, ears = ears.takeIf { it in other.ears } ?: other.ears.first(), muzzle = muzzle.takeIf { it in other.muzzles } ?: other.muzzles.first(),
    )

    companion object {
        val SIZES = 0..100
        val BUILDS = 0..100

        /** The dice. Two colours always differ, short fur is the most common. */
        fun random(random: kotlin.random.Random): PetLook {
            val species = Species.entries.random(random)
            val color = FurColor.entries.random(random)
            return PetLook(
                species = species,
                ears = species.ears.random(random),
                coat = Coat.entries.random(random),
                fur = if (random.nextInt(3) == 0) FurLength.LONG else FurLength.SHORT,
                furColor = color,
                secondColor = (FurColor.entries - color).random(random),
                eyes = PetEyeColor.entries.random(random),
                mouth = PetMouth.entries.random(random),
                wear = PetWear.entries.random(random),
                wearColor = ClothColor.entries.random(random),
                size = SIZES.random(random),
                build = BUILDS.random(random),
                muzzle = species.muzzles.random(random),
            )
        }
    }
}
