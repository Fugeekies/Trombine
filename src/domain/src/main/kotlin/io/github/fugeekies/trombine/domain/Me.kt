package io.github.fugeekies.trombine.domain

/** The sheet of the user, null until they make one. There is never more than one. */
val List<Friend>.me: Friend? get() = find { it.me }

/** Everyone but the user: who the list, the search, the presents and the reminders are about. */
fun List<Friend>.others(): List<Friend> = filter { !it.me }

/** Sheets read from a file someone may have edited: the first "me" stays, the others become friends rather than being lost. */
fun List<Friend>.withSingleMe(): List<Friend> {
    val id = find { it.me && !it.isPet }?.id
    return map { if (it.me && it.id != id) it.copy(me = false) else it }
}

/** The list of friends: the animals living with the user first, since the user is not in it, then the others. */
fun List<Friend>.inListOrder(): List<Friend> {
    val myId = me?.id
    val (mine, others) = others().partition { pet -> pet.links.any { it.friendId == myId && it.kind == LinkKind.HUMAN } }
    return mine + others.petsBesideTheirHuman()
}
