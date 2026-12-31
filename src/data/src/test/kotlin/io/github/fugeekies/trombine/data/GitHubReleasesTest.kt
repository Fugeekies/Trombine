package io.github.fugeekies.trombine.data

import com.sun.net.httpserver.HttpServer
import io.github.fugeekies.trombine.domain.Release
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.*

class GitHubReleasesTest {
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    private var agent: String? = null

    @AfterTest fun stop() = server.stop(0)

    private fun latest(code: Int, answer: String): Release? {
        server.createContext("/latest") { exchange ->
            agent = exchange.requestHeaders.getFirst("User-Agent")
            val bytes = answer.toByteArray()
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        return GitHubReleases("http://${server.address.hostString}:${server.address.port}/latest").latest()
    }

    private fun release(file: String, url: String) = """{"tag_name":"v0.2.0","draft":false,"assets":[{"name":"notes.txt","browser_download_url":"https://github.com/x"},{"name":"$file","size":3,"browser_download_url":"$url"}]}"""

    @Test fun `the version and its file`() {
        val url = "https://github.com/Fugeekies/Trombine/releases/download/v0.2.0/Trombine-0.2.0.apk"
        assertEquals(Release("0.2.0", url), latest(200, release("Trombine-0.2.0.apk", url)))
        assertEquals("Trombine", agent)
    }

    @Test fun `a file from elsewhere is never offered`() = assertNull(latest(200, release("Trombine-0.2.0.apk", "https://example.com/Trombine-0.2.0.apk")))

    @Test fun `no release yet`() = assertNull(latest(404, "{}"))

    @Test fun `too many requests is a failure, not an absence`() {
        assertFailsWith<IOException> { latest(403, "{}") }
    }

    @Test fun `an answer that is not from GitHub`() {
        assertFailsWith<IOException> { latest(200, "<html>Wi-Fi login</html>") }
    }
}
