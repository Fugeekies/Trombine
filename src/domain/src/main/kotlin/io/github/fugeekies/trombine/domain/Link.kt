package io.github.fugeekies.trombine.domain

enum class LinkGroup { FAMILY, RELATION }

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
    ACQUAINTANCES("acquaintances", LinkGroup.RELATION);

    /** The same link, read from the other sheet. */
    val inverse: LinkKind
        get() = when (this) {
            PARENT -> CHILD
            CHILD -> PARENT
            GRANDPARENT -> GRANDCHILD
            GRANDCHILD -> GRANDPARENT
            UNCLE_AUNT -> NEPHEW_NIECE
            NEPHEW_NIECE -> UNCLE_AUNT
            SIBLING, COUSIN, COUPLE, CLOSE_FRIENDS, ACQUAINTANCES -> this
        }
}

/** The friend [friendId] is the [kind] of the friend holding this link. */
data class Link(val friendId: String, val kind: LinkKind)

/**
 * Replaces every link between [id] and [otherId] by [kinds], on both sheets: a link always exists on the two sides.
 * Two friends have at most one link of each group, a brother can also be a close friend.
 */
fun List<Friend>.link(id: String, otherId: String, kinds: Collection<LinkKind>): List<Friend> {
    if (id == otherId || none { it.id == id } || none { it.id == otherId }) return this
    val kept = kinds.distinctBy { it.group }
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
    val written = associate { it.id to it.links.filter { link -> link.friendId != it.id } }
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
