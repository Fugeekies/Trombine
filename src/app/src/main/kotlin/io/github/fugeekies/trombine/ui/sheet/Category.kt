package io.github.fugeekies.trombine.ui.sheet

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.domain.DetailKind.*

/** The tabs, or folders, of a sheet. Allergies are in none of them: they always show, above. */
enum class Category(@param:StringRes val label: Int, val paper: Color, val clip: Color, val kinds: List<DetailKind>) {
    TASTES(R.string.category_tastes, Color(0xffffe9a8), Color(0xffe09a00), listOf(LIKES_EATING, DISLIKES, HOBBY, COLOR)),
    SIZES(R.string.category_sizes, Color(0xffddd2ff), Color(0xff7a4be0), listOf(SIZE)),
    GIFTS(R.string.category_gifts, Color(0xffffd0df), Color(0xffff5a4e), listOf(GIFT)),
    NOTES(R.string.category_notes, Color(0xffd3e8fd), Color(0xff3d5af1), listOf(NOTE)),
    CONTACT(R.string.category_contact, Color(0xffc5efda), Color(0xff128a5e), listOf(PHONE, ADDRESS));

    companion object {
        fun of(kind: DetailKind): Category? = entries.find { kind in it.kinds }
    }
}
