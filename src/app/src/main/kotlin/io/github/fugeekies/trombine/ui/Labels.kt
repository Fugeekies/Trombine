package io.github.fugeekies.trombine.ui

import android.content.res.Resources
import androidx.annotation.StringRes
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import java.time.format.TextStyle
import java.util.Locale

fun Friend.displayName(resources: Resources): String = name.ifBlank { resources.getString(if (me) R.string.me else if (isPet) R.string.unnamed_pet else R.string.unnamed) }

fun Birthday.dateText(resources: Resources): String {
    val month = java.time.Month.of(month).getDisplayName(TextStyle.FULL, Locale.forLanguageTag(resources.getString(R.string.language_tag)))
    return resources.getString(if (day == 1) R.string.birthday_date_first else R.string.birthday_date, day, month)
}

/** "12 août 2019", "août 2019", "été 2019" or "2019". */
fun MomentDate.dateText(resources: Resources): String {
    val month = this.month
    val day = this.day
    val season = this.season
    val start = when {
        season != null -> resources.getString(season.label())
        month == null -> return year.toString()
        day == null -> java.time.Month.of(month).getDisplayName(TextStyle.FULL, Locale.forLanguageTag(resources.getString(R.string.language_tag)))
        else -> Birthday(day, month, year).dateText(resources)
    }
    return resources.getString(R.string.moment_date, start, year)
}

@StringRes
fun Season.label(): Int = when (this) {
    Season.SPRING -> R.string.season_spring
    Season.SUMMER -> R.string.season_summer
    Season.AUTUMN -> R.string.season_autumn
    Season.WINTER -> R.string.season_winter
}

fun inDays(resources: Resources, days: Int): String = when (days) {
    0 -> resources.getString(R.string.today)
    1 -> resources.getString(R.string.tomorrow)
    else -> resources.getString(R.string.in_days, days)
}

/** "31 ans dans 6 jours", or only "dans 6 jours" when the year is unknown. */
fun NextBirthday.countdown(resources: Resources): String =
    listOfNotNull(age?.let { resources.getQuantityString(R.plurals.years, it, it) }, inDays(resources, inDays)).joinToString(" ")

fun heightText(resources: Resources, centimetres: Int): String =
    resources.getString(R.string.metres, centimetres / 100, centimetres % 100)

/** Hair and eyes in words, for the search. */
private fun mainTraits(resources: Resources, look: Look): List<String> = listOf(
    when {
        look.headwear == Headwear.VEIL -> resources.getString(R.string.look_veil)
        look.hair == Hair.NONE -> resources.getString(R.string.look_no_hair)
        else -> resources.getString(R.string.look_hair, resources.getString(look.hairColor.label()))
    },
    resources.getString(R.string.look_eyes, resources.getString(look.eyes.label())),
).map { it.replaceFirstChar(Char::uppercase) }

/** Everything the search can find in a drawing. */
fun searchableTraits(resources: Resources, portrait: Portrait): List<String> = when (portrait) {
    is Look -> characterTraits(resources, portrait)
    is PetLook -> listOf(
        resources.getString(portrait.species.label()),
        resources.getString(R.string.look_fur, resources.getString(portrait.furColor.label())),
        resources.getString(R.string.look_eyes, resources.getString(portrait.eyes.label())),
    ).map { it.replaceFirstChar(Char::uppercase) }
}

private fun characterTraits(resources: Resources, look: Look): List<String> = mainTraits(resources, look) + listOfNotNull(
    R.string.look_glasses.takeIf { look.glasses != Glasses.NONE },
    when (look.beard) {
        Beard.NONE -> null
        Beard.MOUSTACHE -> R.string.look_moustache
        Beard.SHORT, Beard.LONG -> R.string.look_beard
    },
    R.string.look_freckles.takeIf { look.mark == Mark.FRECKLES },
).map(resources::getString)

@StringRes
fun ZodiacSign.label(): Int = when (this) {
    ZodiacSign.ARIES -> R.string.sign_aries
    ZodiacSign.TAURUS -> R.string.sign_taurus
    ZodiacSign.GEMINI -> R.string.sign_gemini
    ZodiacSign.CANCER -> R.string.sign_cancer
    ZodiacSign.LEO -> R.string.sign_leo
    ZodiacSign.VIRGO -> R.string.sign_virgo
    ZodiacSign.LIBRA -> R.string.sign_libra
    ZodiacSign.SCORPIO -> R.string.sign_scorpio
    ZodiacSign.SAGITTARIUS -> R.string.sign_sagittarius
    ZodiacSign.CAPRICORN -> R.string.sign_capricorn
    ZodiacSign.AQUARIUS -> R.string.sign_aquarius
    ZodiacSign.PISCES -> R.string.sign_pisces
}

@StringRes
fun DetailKind.label(pet: Boolean): Int = when (this) {
    DetailKind.ALLERGY -> R.string.kind_allergy
    DetailKind.LIKES_EATING -> if (pet) R.string.kind_likes else R.string.kind_likes_eating
    DetailKind.DISLIKES -> R.string.kind_dislikes
    DetailKind.COLOR -> R.string.kind_color
    DetailKind.SIZE -> R.string.kind_size
    DetailKind.HOBBY -> R.string.kind_hobby
    DetailKind.GIFT -> R.string.kind_gift
    DetailKind.NOTE -> R.string.kind_note
    DetailKind.PHONE -> R.string.kind_phone
    DetailKind.ADDRESS -> R.string.kind_address
    DetailKind.GAME -> R.string.kind_game
    DetailKind.CARE -> R.string.kind_care
    DetailKind.VET -> R.string.kind_vet
}

@StringRes
fun LinkGroup.label(): Int = when (this) {
    LinkGroup.FAMILY -> R.string.link_family
    LinkGroup.RELATION -> R.string.link_relation
    LinkGroup.HOME -> R.string.link_pet
}

@StringRes
fun LinkKind.label(): Int = when (this) {
    LinkKind.PARENT -> R.string.link_parent
    LinkKind.CHILD -> R.string.link_child
    LinkKind.SIBLING -> R.string.link_sibling
    LinkKind.GRANDPARENT -> R.string.link_grandparent
    LinkKind.GRANDCHILD -> R.string.link_grandchild
    LinkKind.UNCLE_AUNT -> R.string.link_uncle_aunt
    LinkKind.NEPHEW_NIECE -> R.string.link_nephew_niece
    LinkKind.COUSIN -> R.string.link_cousin
    LinkKind.COUPLE -> R.string.link_couple
    LinkKind.CLOSE_FRIENDS -> R.string.link_close_friends
    LinkKind.ACQUAINTANCES -> R.string.link_acquaintances
    LinkKind.HUMAN -> R.string.link_human
    LinkKind.PET -> R.string.link_pet
}

/** Name of an editor option, shown under its tile or read aloud for a colour. */
@StringRes
fun Option.label(): Int = when (this) {
    is SkinTone -> when (this) {
        SkinTone.PORCELAIN -> R.string.skin_porcelain
        SkinTone.LIGHT -> R.string.skin_light
        SkinTone.GOLDEN -> R.string.skin_golden
        SkinTone.TAN -> R.string.skin_tan
        SkinTone.BROWN -> R.string.skin_brown
        SkinTone.DEEP -> R.string.skin_deep
    }
    is HairColor -> when (this) {
        HairColor.BLACK -> R.string.hair_color_black
        HairColor.BROWN -> R.string.hair_color_brown
        HairColor.CHESTNUT -> R.string.hair_color_chestnut
        HairColor.BLOND -> R.string.hair_color_blond
        HairColor.LIGHT_BLOND -> R.string.hair_color_light_blond
        HairColor.RED -> R.string.hair_color_red
        HairColor.GREY -> R.string.hair_color_grey
        HairColor.PINK -> R.string.hair_color_pink
        HairColor.BLUE -> R.string.hair_color_blue
    }
    is EyeColor -> when (this) {
        EyeColor.BROWN -> R.string.eyes_brown
        EyeColor.HAZEL -> R.string.eyes_hazel
        EyeColor.GREEN -> R.string.eyes_green
        EyeColor.BLUE -> R.string.eyes_blue
        EyeColor.GREY -> R.string.eyes_grey
    }
    is ClothColor -> when (this) {
        ClothColor.CORAL -> R.string.cloth_coral
        ClothColor.BLUE -> R.string.cloth_blue
        ClothColor.YELLOW -> R.string.cloth_yellow
        ClothColor.GREEN -> R.string.cloth_green
        ClothColor.PURPLE -> R.string.cloth_purple
        ClothColor.WHITE -> R.string.cloth_white
        ClothColor.PINK -> R.string.cloth_pink
        ClothColor.NIGHT -> R.string.cloth_night
    }
    is Face -> when (this) {
        Face.ROUND -> R.string.face_round
        Face.LONG -> R.string.face_long
        Face.SQUARE -> R.string.face_square
        Face.HEART -> R.string.face_heart
    }
    is Hair -> when (this) {
        Hair.NONE -> R.string.none_m
        Hair.SHAVED -> R.string.hair_shaved
        Hair.SHORT -> R.string.hair_short
        Hair.QUIFF -> R.string.hair_quiff
        Hair.CURLY -> R.string.hair_curly
        Hair.AFRO -> R.string.hair_afro
        Hair.BOB -> R.string.hair_bob
        Hair.LONG -> R.string.hair_long
        Hair.LONG_CURLY -> R.string.hair_long_curly
        Hair.BUN -> R.string.hair_bun
        Hair.PONYTAIL -> R.string.hair_ponytail
        Hair.BRAIDS -> R.string.hair_braids
    }
    is Mouth -> when (this) {
        Mouth.SMILE -> R.string.mouth_smile
        Mouth.LAUGH -> R.string.mouth_laugh
        Mouth.SMIRK -> R.string.mouth_smirk
        Mouth.CALM -> R.string.mouth_calm
    }
    is Beard -> when (this) {
        Beard.NONE -> R.string.none_f
        Beard.MOUSTACHE -> R.string.beard_moustache
        Beard.SHORT -> R.string.beard_short
        Beard.LONG -> R.string.beard_long
    }
    is Mark -> when (this) {
        Mark.NONE -> R.string.none_m
        Mark.FRECKLES -> R.string.mark_freckles
        Mark.MOLE -> R.string.mark_mole
        Mark.EARRINGS -> R.string.mark_earrings
    }
    is Glasses -> when (this) {
        Glasses.NONE -> R.string.none_f
        Glasses.ROUND -> R.string.glasses_round
        Glasses.SQUARE -> R.string.glasses_square
        Glasses.SUN -> R.string.glasses_sun
    }
    is Headwear -> when (this) {
        Headwear.NONE -> R.string.none_m
        Headwear.BEANIE -> R.string.head_beanie
        Headwear.CAP -> R.string.head_cap
        Headwear.HEADBAND -> R.string.head_headband
        Headwear.VEIL -> R.string.head_veil
    }
    is Top -> when (this) {
        Top.TSHIRT -> R.string.top_tshirt
        Top.STRIPES -> R.string.top_stripes
        Top.HOODIE -> R.string.top_hoodie
        Top.JACKET -> R.string.top_jacket
        Top.DRESS -> R.string.top_dress
    }
    is Bottom -> when (this) {
        Bottom.JEANS -> R.string.bottom_jeans
        Bottom.BLACK -> R.string.bottom_black
        Bottom.SHORTS -> R.string.bottom_shorts
    }
    is Species -> when (this) {
        Species.DOG -> R.string.species_dog
        Species.CAT -> R.string.species_cat
        Species.RABBIT -> R.string.species_rabbit
        Species.HAMSTER -> R.string.species_hamster
        Species.GUINEA_PIG -> R.string.species_guinea_pig
    }
    is PetEars -> when (this) {
        PetEars.FLOPPY -> R.string.ears_floppy
        PetEars.UPRIGHT -> R.string.ears_upright
        PetEars.FOLDED -> R.string.ears_folded
        PetEars.POINTED -> R.string.ears_pointed
        PetEars.TUFTED -> R.string.ears_tufted
        PetEars.ONE_FOLDED -> R.string.ears_one_folded
        PetEars.ROUND -> R.string.ears_round
        PetEars.PETAL -> R.string.ears_petal
    }
    is Coat -> when (this) {
        Coat.PLAIN -> R.string.coat_plain
        Coat.BIB -> R.string.coat_bib
        Coat.BLAZE -> R.string.coat_blaze
        Coat.PATCHES -> R.string.coat_patches
        Coat.STRIPES -> R.string.coat_stripes
        Coat.MASK -> R.string.coat_mask
    }
    is FurLength -> when (this) {
        FurLength.SHORT -> R.string.fur_short
        FurLength.LONG -> R.string.fur_long
    }
    is FurColor -> when (this) {
        FurColor.BLACK -> R.string.fur_black
        FurColor.CHOCOLATE -> R.string.fur_chocolate
        FurColor.BROWN -> R.string.fur_brown
        FurColor.GINGER -> R.string.fur_ginger
        FurColor.GOLDEN -> R.string.fur_golden
        FurColor.CREAM -> R.string.fur_cream
        FurColor.GREY -> R.string.fur_grey
        FurColor.WHITE -> R.string.fur_white
    }
    is PetEyeColor -> when (this) {
        PetEyeColor.BROWN -> R.string.eyes_brown
        PetEyeColor.AMBER -> R.string.eyes_amber
        PetEyeColor.GREEN -> R.string.eyes_green
        PetEyeColor.BLUE -> R.string.eyes_blue
        PetEyeColor.BLACK -> R.string.eyes_black
    }
    is PetMuzzle -> when (this) {
        PetMuzzle.CLASSIC -> R.string.muzzle_classic
        PetMuzzle.FLAT -> R.string.muzzle_flat
    }
    is PetMouth -> when (this) {
        PetMouth.HAPPY -> R.string.pet_mouth_happy
        PetMouth.TONGUE -> R.string.pet_mouth_tongue
        PetMouth.CALM -> R.string.mouth_calm
    }
    is PetWear -> when (this) {
        PetWear.NONE -> R.string.none_m
        PetWear.COLLAR -> R.string.wear_collar
        PetWear.BANDANA -> R.string.wear_bandana
        PetWear.BOW -> R.string.wear_bow
    }
    else -> error("No label for $this")
}
