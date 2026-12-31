package io.github.fugeekies.trombine

import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.domain.DetailKind.*
import java.time.LocalDate

/** The invented friends of docs/design/mockups/app.js, on the day of the mock-up. */
val MOCKUP_DAY: LocalDate = LocalDate.of(2026, 12, 30)

private fun d(kind: DetailKind, vararg texts: String) = texts.map { Detail(kind, it) }

val INES = Friend(
    "ines", "Inès", "Nénette", Birthday(5, 1, 1996), CardColor.PINK,
    Look(SkinTone.GOLDEN, Face.HEART, Hair.CURLY, HairColor.BROWN, EyeColor.GREEN, Mouth.LAUGH, mark = Mark.EARRINGS, top = Top.STRIPES, topColor = ClothColor.CORAL, height = 164, build = 30),
    d(ALLERGY, "Arachides", "Poils de chat") + d(LIKES_EATING, "Ramen", "Tarte au citron") + d(DISLIKES, "Coriandre") +
        Detail(COLOR, "Vert sapin", 0x1f6b4a) + Detail(COLOR, "Corail", 0xff6f5e) + d(SIZE, "Haut M", "Pointure 38") + d(HOBBY, "Escalade", "Poterie") +
        Detail(GIFT, "Cours de tournage") + Detail(GIFT, "Sac à magnésie", done = true) + d(NOTE, "Sa sœur s’appelle Lina", "Déteste être en retard") +
        d(PHONE, "06 39 98 12 04") + d(ADDRESS, "12 rue des Lilas, 69003 Lyon"),
)

val FRIENDS = listOf(
    INES,
    Friend("malo", "Malo", "Le Grand", Birthday(21, 3, 1993), CardColor.SKY, Look(SkinTone.PORCELAIN, Face.LONG, Hair.QUIFF, HairColor.RED, EyeColor.BLUE, beard = Beard.SHORT, top = Top.JACKET, topColor = ClothColor.GREEN, bottom = Bottom.BLACK, height = 194, build = 25), d(GIFT, "Sonnette de vélo") + d(HOBBY, "Vélo")),
    Friend("awa", "Awa", "", Birthday(14, 6, 1997), CardColor.YELLOW, Look(SkinTone.DEEP, hair = Hair.AFRO, hairColor = HairColor.BLACK, mark = Mark.EARRINGS, glasses = Glasses.ROUND, top = Top.DRESS, topColor = ClothColor.PURPLE, height = 171, build = 55), d(ALLERGY, "Fruits de mer") + d(GIFT, "Pellicules 35 mm", "Livre de Malick Sidibé")),
    Friend("theo", "Théo", "Tété", Birthday(2, 9, 1995), CardColor.MINT, Look(face = Face.SQUARE, hairColor = HairColor.CHESTNUT, eyes = EyeColor.HAZEL, mouth = Mouth.SMIRK, mark = Mark.FRECKLES, headwear = Headwear.CAP, top = Top.HOODIE, topColor = ClothColor.YELLOW, bottom = Bottom.SHORTS, height = 176, build = 80), d(GIFT, "Casquette vintage")),
    Friend("yasmine", "Yasmine", "Yaya", Birthday(30, 10, 1998), CardColor.LILAC, Look(SkinTone.TAN, eyes = EyeColor.HAZEL, headwear = Headwear.VEIL, headwearColor = ClothColor.BLUE, top = Top.HOODIE, topColor = ClothColor.PINK, bottom = Bottom.BLACK, height = 158, build = 40), d(DISLIKES, "Arachides (trop sec)") + d(GIFT, "Brassard de course")),
    Friend("jules", "Jules", "", Birthday(11, 12, 1990), CardColor.PEACH, Look(face = Face.LONG, hair = Hair.BOB, hairColor = HairColor.BLOND, eyes = EyeColor.GREY, mouth = Mouth.CALM, glasses = Glasses.SQUARE, topColor = ClothColor.NIGHT, height = 181, build = 45), d(GIFT, "Médiators gravés")),
).link("ines", "malo", listOf(LinkKind.COUPLE)).link("ines", "awa", listOf(LinkKind.CLOSE_FRIENDS)).link("theo", "ines", listOf(LinkKind.UNCLE_AUNT))

class MemoryRepository(var saved: List<Friend>, private val damaged: Boolean = false) : FriendRepository {
    override fun load() = LoadedFriends(saved, damaged)
    override fun save(friends: List<Friend>) {
        saved = friends
    }
}

/** The animals of docs/design/mockups/animaux.html, each with the friend it lives with. */
val PETS = listOf(
    Friend("biscotte", "Biscotte", birthday = Birthday(6, 2, 2021), card = CardColor.SKY, breed = "Beagle",
        pet = PetLook(Species.DOG, coat = Coat.BLAZE, wear = PetWear.BANDANA, mouth = PetMouth.TONGUE),
        details = d(LIKES_EATING, "Carottes", "Fromage") + d(DISLIKES, "L’orage") + d(GAME, "Balle qui couine") + d(ALLERGY, "Poulet") + d(CARE, "Vaccin en mars", "Antipuces chaque mois") +
            d(GIFT, "Tapis de fouille") + d(NOTE, "Se promène à 18 h", "Tire un peu en laisse") + d(VET, "02 61 91 27 40")),
    Friend("pixel", "Pixel", birthday = Birthday(19, 5, 2019), card = CardColor.PINK, breed = "Européen",
        pet = PetLook(Species.CAT, coat = Coat.STRIPES, furColor = FurColor.GINGER, eyes = PetEyeColor.GREEN, wear = PetWear.COLLAR, wearColor = ClothColor.BLUE), details = d(GIFT, "Arbre à chat")),
    Friend("caramel", "Caramel", birthday = Birthday(2, 4, 2023), card = CardColor.YELLOW, breed = "Bélier",
        pet = PetLook(Species.RABBIT, PetEars.FLOPPY, Coat.BIB, furColor = FurColor.GOLDEN, wear = PetWear.BOW, wearColor = ClothColor.PURPLE)),
    Friend("noisette", "Noisette", card = CardColor.MINT, pet = PetLook(Species.HAMSTER, coat = Coat.BIB, furColor = FurColor.GOLDEN, eyes = PetEyeColor.BLACK)),
    Friend("popcorn", "Popcorn", card = CardColor.LILAC, pet = PetLook(Species.GUINEA_PIG, coat = Coat.PATCHES, fur = FurLength.LONG, furColor = FurColor.WHITE, secondColor = FurColor.BROWN, eyes = PetEyeColor.BLACK)),
)

val EVERYONE = (FRIENDS + PETS).link("biscotte", "malo", listOf(LinkKind.HUMAN)).link("pixel", "ines", listOf(LinkKind.HUMAN)).link("caramel", "awa", listOf(LinkKind.HUMAN))
    .link("noisette", "theo", listOf(LinkKind.HUMAN)).link("popcorn", "yasmine", listOf(LinkKind.HUMAN))

/** The invented memories of docs/design/mockups/dates.html. */
val WITH_DATES = EVERYONE
    .withMoment(Moment("corsica", "Vacances en Corse", MomentDate(2019, season = Season.SUMMER)), listOf("ines", "malo", "awa", "biscotte"))
    .withMoment(Moment("meeting", "Première rencontre", MomentDate(2017, 9, 4)), listOf("ines", "awa"))
    .withMoment(Moment("marathon", "Premier marathon", MomentDate(2024)), listOf("ines"))
    .withMoment(Moment("moving", "Emménagement", MomentDate(2021, 5)), listOf("ines", "malo"))

/** The user of docs/design/mockups/ma-fiche.html. */
val ME = Friend("me", "Camille", birthday = Birthday(17, 4, 1994), card = CardColor.MINT,
    look = Look(SkinTone.TAN, hair = Hair.BUN, hairColor = HairColor.BLACK, eyes = EyeColor.HAZEL, mouth = Mouth.LAUGH, glasses = Glasses.ROUND, top = Top.HOODIE, topColor = ClothColor.CORAL, height = 168, build = 40),
    details = d(ALLERGY, "Kiwi") + d(HOBBY, "Aquarelle") + d(GIFT, "Pinceaux"), me = true)

val EVERYONE_AND_ME = (EVERYONE + ME).link("me", "jules", listOf(LinkKind.COUPLE)).link("popcorn", "yasmine", emptyList()).link("popcorn", "me", listOf(LinkKind.HUMAN))
