package io.github.fugeekies.trombine.ui.sheet

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.domain.DetailKind.*

/** The tabs, or folders, of a sheet. An animal has fewer of them, with [petKinds] inside. [DATES] holds no detail but the moments. */
enum class Category(@param:StringRes val label: Int, val paper: Color, val clip: Color, private val kinds: List<DetailKind>, private val petKinds: List<DetailKind> = emptyList()) {
    TASTES(R.string.category_tastes, Color(0xffffe9a8), Color(0xffe09a00), listOf(LIKES_EATING, DISLIKES, HOBBY, COLOR), listOf(LIKES_EATING, DISLIKES, GAME)),
    ALLERGIES(R.string.kind_allergy, Color(0xffffd9d5), Color(0xffc9241a), listOf(ALLERGY)),
    HEALTH(R.string.category_health, Color(0xffffd9d5), Color(0xffc9241a), emptyList(), listOf(ALLERGY, CARE)),
    SIZES(R.string.category_sizes, Color(0xffddd2ff), Color(0xff7a4be0), listOf(SIZE)),
    GIFTS(R.string.category_gifts, Color(0xffffd0df), Color(0xffe0488b), listOf(GIFT), listOf(GIFT)),
    NOTES(R.string.category_notes, Color(0xffd3e8fd), Color(0xff3d5af1), listOf(NOTE), listOf(NOTE)),
    DATES(R.string.category_dates, Color(0xffffd9b8), Color(0xffd95f02), emptyList()),
    CONTACT(R.string.category_contact, Color(0xffc5efda), Color(0xff128a5e), listOf(PHONE, ADDRESS), listOf(VET));

    fun kinds(pet: Boolean): List<DetailKind> = if (pet) petKinds else kinds

    companion object {
        fun all(pet: Boolean): List<Category> = entries.filter { it == DATES || it.kinds(pet).isNotEmpty() }
        fun of(kind: DetailKind, pet: Boolean): Category? = entries.find { kind in it.kinds(pet) }
    }
}
