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

/** What can be noted on a sheet. */
enum class DetailKind(override val id: String) : Option {
    ALLERGY("allergy"), LIKES_EATING("likes-eating"), DISLIKES("dislikes"), COLOR("color"),
    SIZE("size"), HOBBY("hobby"), GIFT("gift"), NOTE("note"), PHONE("phone"), ADDRESS("address"),
}

/** One thing to remember. [color] is the swatch of a favourite colour (0xRRGGBB), [done] a gift already given. */
data class Detail(
    val kind: DetailKind,
    val text: String,
    val color: Int? = null,
    val done: Boolean = false,
)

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
) {
    val giftIdeas: List<Detail> get() = details.filter { it.kind == DetailKind.GIFT }
}

/** The card colour used the least, so that neighbours differ. */
fun nextCardColor(friends: List<Friend>): CardColor =
    CardColor.entries.minBy { color -> friends.count { it.card == color } }
