package io.github.fugeekies.trombine.domain

import java.io.IOException

/** A published version of Trombine, and where to download it. */
data class Release(val version: String, val download: String) {
    /** Compares numbers, not letters: 0.10.0 comes after 0.9.0. A local build ("0.0.0-dev") is older than any release. */
    fun isNewerThan(installed: String): Boolean {
        val (mine, other) = numbers(version) to numbers(installed)
        return (0 until maxOf(mine.size, other.size))
            .map { mine.getOrElse(it) { 0 } compareTo other.getOrElse(it) { 0 } }
            .firstOrNull { it != 0 }?.let { it > 0 } ?: false
    }

    private fun numbers(version: String) = version.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
}

/** Where the releases are published. */
fun interface ReleaseSource {
    /** The latest release, or null when there is none to install. */
    @Throws(IOException::class)
    fun latest(): Release?
}
