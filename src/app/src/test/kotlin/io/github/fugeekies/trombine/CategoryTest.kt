package io.github.fugeekies.trombine

import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.ui.sheet.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryTest {
    /** A kind left out would be saved but never shown. */
    @Test fun `every kind is in one category`() = listOf(false, true).forEach { pet ->
        assertEquals(DetailKind.entries.filter { if (pet) it.forPets else it.forPeople }, Category.all(pet).flatMap { it.kinds(pet) }.sorted())
    }
}
