package io.github.gentokuchuu.mobilewebview

import java.net.URI
import java.net.URLDecoder

class PageAddress private constructor(private val pagePath: String) {
    val webUrl: String = URI("https", HOST, "/$pagePath", null).toASCIIString()

    private val folder: String = pagePath.substringBeforeLast('/', "")

    fun isInsideGame(url: String): Boolean = url.startsWith(SITE)

    fun isOtherSite(url: String): Boolean = !isInsideGame(url) && WEB_ADDRESSES.any { url.startsWith(it) }

    fun mayOpen(url: String, isMainFrame: Boolean): Boolean = if (isMainFrame) isInsideGame(url) else !isOtherSite(url)

    fun filePathOf(url: String): String? {
        if (!isInsideGame(url)) return null
        val path = decode(url.removePrefix(SITE).substringBefore('#').substringBefore('?')) ?: return null
        val isSafe = path.split('/').none { it.isEmpty() || it == "." || it == ".." }
        val isInFolder = folder.isEmpty() || path.startsWith("$folder/")
        return path.takeIf { isSafe && isInFolder }
    }

    private fun decode(path: String): String? =
        if (BROKEN_CODE in path) null else URLDecoder.decode(path.replace("+", "%2B"), "UTF-8")

    companion object {
        const val HOST = "appassets.androidplatform.net"
        private const val SITE = "https://$HOST/"
        private val WEB_ADDRESSES = listOf("https://", "http://")
        private const val GAME_FILES = "res://"
        private val BROKEN_CODE = Regex("%(?![0-9a-fA-F]{2})")

        fun of(gameUrl: String): PageAddress? {
            val path = gameUrl.removePrefix(GAME_FILES)
            return if (gameUrl.startsWith(GAME_FILES) && path.isNotEmpty()) PageAddress(path) else null
        }
    }
}
