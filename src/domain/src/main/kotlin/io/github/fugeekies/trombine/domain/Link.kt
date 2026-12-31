package io.github.fugeekies.trombine.domain

/** [HOME] is between an animal and a person, the others between any two friends, animals or not. */
enum class LinkGroup { FAMILY, RELATION, HOME }

/** What the other friend is to the one whose sheet is open, in display order. */
enum class LinkKind(override val id: String, val group: LinkGroup) : Option {
    PARENT("parent", LinkGroup.FAMILY),
    CHILD("child", LinkGroup.FAMILY),
    SIBLING("sibling", LinkGroup.FAMILY),
    GRANDPARENT("grandparent", LinkGroup.FAMILY),
    GRANDCHILD("grandchild", LinkGroup.FAMILY),
    UNCLE_AUNT("uncle-aunt", LinkGroup.FAMILY),
    NEPHEW_NIECE("nephew-niece", LinkGroup.FAMILY),
    COUSIN("cousin", LinkGroup.FAMILY),
    COUPLE("couple", LinkGroup.RELATION),
    CLOSE_FRIENDS("close-friends", LinkGroup.RELATION),
    ACQUAINTANCES("acquaintances", LinkGroup.RELATION),

    /** The person an animal lives with, seen from the sheet of the animal. */
    HUMAN("human", LinkGroup.HOME),
    PET("pet", LinkGroup.HOME);

    /** The same link, read from the other sheet. */
    val inverse: LinkKind
        get() = when (this) {
            PARENT -> CHILD
            CHILD -> PARENT
            GRANDPARENT -> GRANDCHILD
            GRANDCHILD -> GRANDPARENT
            UNCLE_AUNT -> NEPHEW_NIECE
            NEPHEW_NIECE -> UNCLE_AUNT
            HUMAN -> PET
            PET -> HUMAN
            SIBLING, COUSIN, COUPLE, CLOSE_FRIENDS, ACQUAINTANCES -> this
        }
}

/** Whether this can be what [other] is to [holder]: only an animal lives with a person, everything else is for all. */
fun LinkKind.fits(holder: Friend, other: Friend): Boolean = when (this) {
    LinkKind.HUMAN -> holder.isPet && !other.isPet
    LinkKind.PET -> !holder.isPet && other.isPet
    else -> true
}

/** The friend [friendId] is the [kind] of the friend holding this link. */
data class Link(val friendId: String, val kind: LinkKind)

/**
 * Replaces every link between [id] and [otherId] by [kinds], on both sheets: a link always exists on the two sides.
 * Kinds that make no sense between them are left out. Two friends have at most one link of each group, a brother can also be a close friend.
 */
fun List<Friend>.link(id: String, otherId: String, kinds: Collection<LinkKind>): List<Friend> {
    if (id == otherId) return this
    val holder = find { it.id == id } ?: return this
    val other = find { it.id == otherId } ?: return this
    val kept = kinds.filter { it.fits(holder, other) }.distinctBy { it.group }
    return map { friend ->
        when (friend.id) {
            id -> friend.withLinks(otherId, kept)
            otherId -> friend.withLinks(id, kept.map { it.inverse })
            else -> friend
        }
    }
}

private fun Friend.withLinks(otherId: String, kinds: List<LinkKind>) =
    copy(links = links.filter { it.friendId != otherId } + kinds.map { Link(otherId, it) })

/** Removes a friend and every link to them. */
fun List<Friend>.without(id: String): List<Friend> =
    filter { it.id != id }.map { friend -> friend.copy(links = friend.links.filter { it.friendId != id }) }

/** Friends read from a file someone may have edited: links to nobody are dropped, one-sided ones get their other side. */
fun List<Friend>.withMendedLinks(): List<Friend> {
    val byId = associateBy { it.id }
    val written = associate { friend ->
        friend.id to friend.links.filter { link -> link.friendId != friend.id && byId[link.friendId]?.let { link.kind.fits(friend, it) } != false }
    }
    return map { friend ->
        val received = written.flatMap { (id, links) -> links.filter { it.friendId == friend.id }.map { Link(id, it.kind.inverse) } }
        val own = written.getValue(friend.id).filter { it.friendId in written }
        // Both sides must agree: when they contradict each other, the friend who comes first in the list is right.
        val order = keys(written)
        val links = (own + received).groupBy { it.friendId to it.kind.group }.map { (key, choices) ->
            val ownFirst = order.getValue(friend.id) < order.getValue(key.first)
            if (ownFirst) choices.first() else received.firstOrNull { it.friendId == key.first && it.kind.group == key.second } ?: choices.first()
        }
        friend.copy(links = links)
    }
}

private fun keys(friends: Map<String, *>): Map<String, Int> = friends.keys.withIndex().associate { it.value to it.index }

/** The order of the list: each animal right after the first person it lives with, the others where they are. */
fun List<Friend>.petsBesideTheirHuman(): List<Friend> {
    val people = filter { !it.isPet }.map { it.id }.toSet()
    val humanOf = filter { it.isPet }.associate { pet -> pet.id to pet.links.firstOrNull { it.kind == LinkKind.HUMAN && it.friendId in people }?.friendId }
    return filter { humanOf[it.id] == null }.flatMap { friend -> listOf(friend) + filter { humanOf[it.id] == friend.id } }
}
