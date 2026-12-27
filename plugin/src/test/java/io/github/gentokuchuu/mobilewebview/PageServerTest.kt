package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PageServerTest {
    private val site = "https://${PageAddress.HOST}/page"
    private val song = ByteArray(100) { it.toByte() }
    private val files = mapOf("page/index.html" to "<!DOCTYPE html><html>".toByteArray(), "page/song.mp3" to song, "secret.json" to song)
    private val server = PageServer(PageAddress.of("res://page/index.html")!!) { files[it]?.inputStream() }

    @Test
    fun wholeFile() {
        val answer = server.answer(PageRequest("$site/index.html", isPage = true))!!
        assertEquals(200, answer.status)
        assertEquals("text/html", answer.mimeType)
        assertEquals("utf-8", answer.encoding)
        assertEquals("<!DOCTYPE html>${PageScript.INSERTED}<html>", answer.body.reader().readText())
    }

    @Test
    fun pageReadAsAFileIsUnchanged() {
        val answer = server.answer(PageRequest("$site/index.html"))!!
        assertEquals("<!DOCTYPE html><html>", answer.body.reader().readText())
    }

    @Test
    fun part() {
        val answer = server.answer(PageRequest("$site/song.mp3", range = "bytes=10-19"))!!
        assertEquals(206, answer.status)
        assertEquals("bytes 10-19/100", answer.headers["Content-Range"])
        assertNull(answer.encoding)
        assertArrayEquals(song.copyOfRange(10, 20), answer.body.readBytes())
    }

    @Test
    fun rangeThatMakesNoSenseGetsTheWholeFile() = assertEquals(200, server.answer(PageRequest("$site/song.mp3", range = "bytes=x"))!!.status)

    @Test
    fun missingFile() = assertEquals(404, server.answer(PageRequest("$site/nothing.png"))!!.status)

    @Test
    fun fileOutsideThePageFolderLooksMissing() =
        assertEquals(404, server.answer(PageRequest("https://${PageAddress.HOST}/secret.json"))!!.status)

    @Test
    fun filesOfOtherSitesAreLeftToTheWebView() = assertNull(server.answer(PageRequest("https://example.com/a.js")))

    @Test
    fun pagesOfOtherSitesAreRefused() =
        assertEquals(403, server.answer(PageRequest("https://example.com/", isPage = true))!!.status)

    @Test
    fun pagesWithoutASiteAreLeftToTheWebView() {
        assertNull(server.answer(PageRequest("about:blank", isPage = true)))
        assertNull(server.answer(PageRequest("data:text/html,hi", isPage = true)))
    }
}
