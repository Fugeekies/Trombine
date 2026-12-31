package io.github.fugeekies.trombine.data

import io.github.fugeekies.trombine.domain.Release
import io.github.fugeekies.trombine.domain.ReleaseSource
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** The only thing Trombine reads from the Internet. Nothing about the sheets or the phone goes with the request. */
class GitHubReleases(private val address: String = "https://api.github.com/repos/Fugeekies/Trombine/releases/latest") : ReleaseSource {
    private val json = Json { ignoreUnknownKeys = true }

    override fun latest(): Release? {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT
            connection.readTimeout = TIMEOUT
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            // Otherwise Android sends the model of the phone.
            connection.setRequestProperty("User-Agent", "Trombine")
            return when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> read(connection.inputStream.use { it.readBytes().decodeToString() })
                HttpURLConnection.HTTP_NOT_FOUND -> null
                else -> throw IOException("GitHub answered $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun read(text: String): Release? {
        val release = try {
            json.decodeFromString<ReleaseDto>(text)
        } catch (e: SerializationException) {
            throw IOException("Unreadable answer", e)
        } catch (e: IllegalArgumentException) {
            throw IOException("Unreadable answer", e)
        }
        // Only a file of this repository is ever opened.
        val apk = release.assets.find { it.name.endsWith(".apk") && it.url.startsWith(DOWNLOADS) } ?: return null
        return Release(release.tag.removePrefix("v"), apk.url)
    }

    @Serializable
    private data class ReleaseDto(@SerialName("tag_name") val tag: String, val assets: List<AssetDto> = emptyList())

    @Serializable
    private data class AssetDto(val name: String, @SerialName("browser_download_url") val url: String)

    private companion object {
        const val TIMEOUT = 10_000
        const val DOWNLOADS = "https://github.com/Fugeekies/Trombine/releases/download/"
    }
}
