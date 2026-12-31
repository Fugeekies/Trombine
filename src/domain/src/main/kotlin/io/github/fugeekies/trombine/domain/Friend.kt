package io.github.fugeekies.trombine.domain

/** Background of a friend's card and sheet. */
enum class CardColor(override val id: String, override val rgb: Int) : ColorOption {
    PINK("pink", 0xffc2d4),
    SKY("sky", 0xb8def9),
    YELLOW("yellow", 0xffe08a),
    MINT("mint", 0xc5efda),
    LILAC("lilac", 0xd9ccff),
    PEACH("peach", 0xffd2ad),
}

/** What can be noted on a sheet: of a friend, of an animal, or both. */
enum class DetailKind(override val id: String, val forPeople: Boolean = true, val forPets: Boolean = false) : Option {
    ALLERGY("allergy", forPets = true), LIKES_EATING("likes-eating", forPets = true), DISLIKES("dislikes", forPets = true), COLOR("color"),
    SIZE("size"), HOBBY("hobby"), GIFT("gift", forPets = true), NOTE("note", forPets = true), PHONE("phone"), ADDRESS("address"),
    GAME("game", forPeople = false, forPets = true), CARE("care", forPeople = false, forPets = true), VET("vet", forPeople = false, forPets = true);

    fun fits(friend: Friend): Boolean = if (friend.isPet) forPets else forPeople
}

/** One thing to remember. [color] is the swatch of a favourite colour (0xRRGGBB), [done] a gift already given. */
data class Detail(
    val kind: DetailKind,
    val text: String,
    val color: Int? = null,
    val done: Boolean = false,
)

/** A sheet: a friend, or an animal when there is a [pet]. */
data class Friend(
    val id: String,
    /** Empty until the user types one. */
    val name: String = "",
    val nickname: String = "",
    val birthday: Birthday? = null,
    val card: CardColor = CardColor.PINK,
    val look: Look = Look(),
    val details: List<Detail> = emptyList(),
    /** Always mirrored on the other sheet: change them with [link]. */
    val links: List<Link> = emptyList(),
    /** How the animal looks, null for a person. */
    val pet: PetLook? = null,
    /** Only for an animal. */
    val breed: String = "",
    /** Shared with everyone who was there: change them with [withMoment]. */
    val moments: List<Moment> = emptyList(),
    /** The user themselves: see [List.me]. */
    val me: Boolean = false,
) {
    val isPet: Boolean get() = pet != null

    /** What is drawn. */
    val portrait: Portrait get() = pet ?: look

    fun with(portrait: Portrait): Friend = when (portrait) {
        is Look -> copy(look = portrait)
        is PetLook -> copy(pet = portrait)
    }

    val giftIdeas: List<Detail> get() = details.filter { it.kind == DetailKind.GIFT }
}

/** The card colour used the least, so that neighbours differ. */
fun nextCardColor(friends: List<Friend>): CardColor =
    CardColor.entries.minBy { color -> friends.count { it.card == color } }
