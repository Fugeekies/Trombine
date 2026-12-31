package io.github.fugeekies.trombine.domain

import java.text.Normalizer

/** Why a friend is in the results. */
sealed interface Match {
    data class InDetail(val detail: Detail) : Match

    /** What the drawing shows, in words: "Yeux verts". */
    data class InLook(val text: String) : Match

    data class InLink(val link: Link) : Match
    data class InMoment(val moment: Moment) : Match
    data object InName : Match
}

data class SearchResult(val friend: Friend, val matches: List<Match>)

private val ACCENTS = Regex("\\p{Mn}+")

/** Lower case, without accents: "Théo" and "theo" are the same. */
fun normalize(text: String): String =
    ACCENTS.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "").lowercase().replace('’', '\'').trim()

/**
 * Looks for [query] everywhere: details, looks (put into words by [describe], in the user's language), links ([linkText]), important dates (title, and date written by [dateText]), then names.
 * The sheet of the user is left out.
 * Allergies come first, in a sheet and between friends: missing one is the mistake that matters.
 */
fun search(
    friends: List<Friend>, query: String, linkText: (LinkKind) -> String = { "" }, dateText: (MomentDate) -> String = { "" }, describe: (Portrait) -> List<String>,
): List<SearchResult> {
    val wanted = normalize(query)
    if (wanted.isEmpty()) return emptyList()
    return friends.others().mapNotNull { friend ->
        val matches = buildList {
            friend.details.filter { wanted in normalize(it.text) }.sortedBy { it.kind }.mapTo(this, Match::InDetail)
            describe(friend.portrait).filter { wanted in normalize(it) }.mapTo(this, Match::InLook)
            friend.links.filter { wanted in normalize(linkText(it.kind)) }.sortedBy { it.kind }.mapTo(this, Match::InLink)
            friend.moments.filter { wanted in normalize(it.title) || wanted in normalize(dateText(it.date)) }.inOrder().mapTo(this, Match::InMoment)
            if (isEmpty() && (wanted in normalize(friend.name) || wanted in normalize(friend.nickname) || wanted in normalize(friend.breed))) add(Match.InName)
        }
        if (matches.isEmpty()) null else SearchResult(friend, matches)
    }.sortedByDescending { result -> result.matches.any { it is Match.InDetail && it.detail.kind == DetailKind.ALLERGY } }
}
