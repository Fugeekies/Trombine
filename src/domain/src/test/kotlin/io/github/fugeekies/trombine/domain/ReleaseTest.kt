package io.github.fugeekies.trombine.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReleaseTest {
    private fun newer(version: String, installed: String) = Release(version, "").isNewerThan(installed)

    @Test fun `a higher number is newer, whatever its length`() {
        assertTrue(newer("0.2.0", "0.1.0"))
        assertTrue(newer("0.10.0", "0.9.3"))
        assertTrue(newer("1.0", "0.9.9"))
        assertTrue(newer("0.1.1", "0.1"))
    }

    @Test fun `the same or an older one is not`() {
        assertFalse(newer("0.1.0", "0.1.0"))
        assertFalse(newer("0.1", "0.1.0"))
        assertFalse(newer("0.9.9", "1.0.0"))
    }

    @Test fun `a local build is older than any release`() = assertTrue(newer("0.1.0", "0.0.0-dev"))
}
