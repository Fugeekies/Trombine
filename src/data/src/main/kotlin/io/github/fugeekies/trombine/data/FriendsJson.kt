package io.github.fugeekies.trombine.data

import io.github.fugeekies.trombine.domain.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val APP = "trombine"
private const val VERSION = 3

/** Before the sheet of the user, important dates, and family and relation links for animals. Version 0.1.0 would lose these: it must refuse the file. */
private const val VERSION_WITH_PETS = 2

/** Without an animal, it stays readable by the first versions. They would lose the animals: they must refuse the others. */
private const val VERSION_WITHOUT_PETS = 1

/** The same JSON serves the file kept on the phone and the backups. */
object FriendsJson : BackupFormat {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = false
    }

    override fun write(friends: List<Friend>): String =
        json.encodeToString(FileDto(APP, versionFor(friends), friends.map(FriendDto::of)))

    /** The oldest version able to hold these friends. */
    private fun versionFor(friends: List<Friend>): Int = when {
        friends.me != null -> VERSION
        friends.any { friend -> friend.isPet && friend.links.any { it.kind.group != LinkGroup.HOME } } -> VERSION
        friends.any { it.moments.isNotEmpty() } -> VERSION
        friends.any { it.isPet } -> VERSION_WITH_PETS
        else -> VERSION_WITHOUT_PETS
    }

    override fun read(text: String): List<Friend> {
        val file = try {
            json.decodeFromString<FileDto>(text.removePrefix("\uFEFF"))
        } catch (e: SerializationException) {
            throw UnreadableBackupException("Not a Trombine file", e)
        } catch (e: IllegalArgumentException) {
            throw UnreadableBackupException("Not a Trombine file", e)
        }
        if (file.app != APP) throw UnreadableBackupException("Not a Trombine file")
        if (file.version > VERSION) throw UnreadableBackupException("Written by a newer version")
        return file.friends.map(FriendDto::toFriend).distinctBy { it.id }.withSingleMe().withMendedLinks().withMendedMoments()
    }
}

@Serializable
private data class FileDto(val app: String, val version: Int, val friends: List<FriendDto>)

@Serializable
private data class FriendDto(
    val id: String,
    val name: String = "",
    val nickname: String = "",
    val birthday: BirthdayDto? = null,
    val card: String = "",
    val look: LookDto,
    val details: List<DetailDto> = emptyList(),
    val links: List<LinkDto> = emptyList(),
    val pet: PetDto? = null,
    val breed: String = "",
    val moments: List<MomentDto> = emptyList(),
    val me: Boolean = false,
) {
    fun toFriend() = Friend(
        id, name, nickname,
        birthday?.takeIf { Birthday.isValid(it.day, it.month, it.year) }?.let { Birthday(it.day, it.month, it.year) },
        option(card, CardColor.PINK), look.toLook(), details.map(DetailDto::toDetail),
        links.mapNotNull(LinkDto::toLink), pet?.toPetLook(), breed, moments.mapNotNull(MomentDto::toMoment), me,
    ).let { friend ->
        // A kind made for the others would have no place on this sheet: its text must not disappear.
        // So does the title of a moment whose year cannot be read.
        friend.copy(details = friend.details.map { if (it.kind.fits(friend)) it else it.copy(kind = DetailKind.NOTE) } + moments.filter { it.toMoment() == null }.map { Detail(DetailKind.NOTE, it.title) })
    }

    companion object {
        fun of(f: Friend) = FriendDto(
            f.id, f.name, f.nickname, f.birthday?.let { BirthdayDto(it.day, it.month, it.year) },
            f.card.id, LookDto.of(f.look), f.details.map { DetailDto(it.kind.id, it.text, it.color?.let(::hex), it.done) },
            f.links.map { LinkDto(it.friendId, it.kind.id) }, f.pet?.let(PetDto::of), f.breed, f.moments.map(MomentDto::of), f.me,
        )
    }
}

@Serializable
private data class BirthdayDto(val day: Int, val month: Int, val year: Int? = null)

@Serializable
private data class DetailDto(val kind: String, val text: String, val color: String? = null, val done: Boolean = false) {
    // An unknown kind becomes a note: its text must not disappear.
    fun toDetail() = Detail(option(kind, DetailKind.NOTE), text, color?.removePrefix("#")?.toIntOrNull(16)?.and(0xffffff), done)
}

@Serializable
private data class LinkDto(val friend: String, val kind: String) {
    // An unknown kind is dropped: showing another one would be a lie.
    fun toLink() = LinkKind.entries.find { it.id == kind }?.let { Link(friend, it) }
}

@Serializable
private data class MomentDto(val id: String, val title: String, val year: Int = 0, val month: Int? = null, val day: Int? = null, val season: String? = null) {
    /** What cannot be read is left out, the rest of the date stays. Null without a year. */
    fun toMoment(): Moment? {
        val known = Season.entries.find { it.id == season }
        val (month, day, season) = listOf(Triple(month, day, known), Triple(month, null, null), Triple(null, null, known), Triple(null, null, null))
            .find { (month, day, season) -> MomentDate.isValid(year, month, day, season) } ?: return null
        return Moment(id, title, MomentDate(year, month, day, season))
    }

    companion object {
        fun of(m: Moment) = MomentDto(m.id, m.title, m.date.year, m.date.month, m.date.day, m.date.season?.id)
    }
}

@Serializable
private data class LookDto(
    val skin: String, val face: String, val hair: String, @SerialName("hair-color") val hairColor: String,
    val eyes: String, val mouth: String, val beard: String, val mark: String, val glasses: String,
    val headwear: String, @SerialName("headwear-color") val headwearColor: String,
    val top: String, @SerialName("top-color") val topColor: String, val bottom: String,
    val height: Int, val build: Int,
) {
    fun toLook(): Look {
        val d = Look()
        return Look(
            option(skin, d.skin), option(face, d.face), option(hair, d.hair), option(hairColor, d.hairColor),
            option(eyes, d.eyes), option(mouth, d.mouth), option(beard, d.beard), option(mark, d.mark),
            option(glasses, d.glasses), option(headwear, d.headwear), option(headwearColor, d.headwearColor),
            option(top, d.top), option(topColor, d.topColor), option(bottom, d.bottom),
            height.coerceIn(Look.HEIGHTS), build.coerceIn(Look.BUILDS),
        )
    }

    companion object {
        fun of(l: Look) = LookDto(
            l.skin.id, l.face.id, l.hair.id, l.hairColor.id, l.eyes.id, l.mouth.id, l.beard.id, l.mark.id, l.glasses.id,
            l.headwear.id, l.headwearColor.id, l.top.id, l.topColor.id, l.bottom.id, l.height, l.build,
        )
    }
}

@Serializable
private data class PetDto(
    val species: String, val ears: String, val coat: String, val fur: String, @SerialName("fur-color") val furColor: String,
    @SerialName("second-color") val secondColor: String, val eyes: String, val mouth: String,
    val wear: String, @SerialName("wear-color") val wearColor: String, val size: Int, val build: Int,
    /** Not in the files of version 0.1.0. */
    val muzzle: String = PetMuzzle.CLASSIC.id,
) {
    fun toPetLook(): PetLook {
        val d = PetLook(option(species, Species.DOG))
        return PetLook(
            d.species, option(ears, d.ears), option(coat, d.coat), option(fur, d.fur), option(furColor, d.furColor),
            option(secondColor, d.secondColor), option(eyes, d.eyes), option(mouth, d.mouth), option(wear, d.wear),
            option(wearColor, d.wearColor), size.coerceIn(PetLook.SIZES), build.coerceIn(PetLook.BUILDS), option(muzzle, d.muzzle),
        ).of(d.species)
    }

    companion object {
        fun of(l: PetLook) = PetDto(
            l.species.id, l.ears.id, l.coat.id, l.fur.id, l.furColor.id, l.secondColor.id, l.eyes.id, l.mouth.id,
            l.wear.id, l.wearColor.id, l.size, l.build, l.muzzle.id,
        )
    }
}

private fun hex(rgb: Int) = "#%06x".format(rgb)

/** An option this version does not know (file of a later one) falls back on the default. */
private inline fun <reified T> option(id: String, default: T): T where T : Enum<T>, T : Option =
    enumValues<T>().find { it.id == id } ?: default
