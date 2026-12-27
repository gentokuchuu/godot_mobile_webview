package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageRequestTest {
    private val url = "https://${PageAddress.HOST}/page/index.html"
    private val pageHeaders = mapOf("Accept" to "text/html,application/xhtml+xml,*/*;q=0.8")

    @Test
    fun mainPageIsAPageWhateverItAccepts() {
        assertTrue(PageRequest.of(url, emptyMap(), isForMainFrame = true).isPage)
        assertTrue(PageRequest.of(url, mapOf("Accept" to "*/*"), isForMainFrame = true).isPage)
    }

    @Test
    fun frameIsAPage() = assertTrue(PageRequest.of(url, pageHeaders, isForMainFrame = false).isPage)

    @Test
    fun picturesSoundsAndDataAreNotPages() {
        for (accept in listOf("image/avif,image/webp,*/*;q=0.8", "*/*", "text/css,*/*;q=0.1", "application/json, text/html")) {
            assertFalse(accept, PageRequest.of(url, mapOf("Accept" to accept), isForMainFrame = false).isPage)
        }
        assertFalse(PageRequest.of(url, emptyMap(), isForMainFrame = false).isPage)
    }

    @Test
    fun capitalLettersInHeaderNamesDoNotMatter() {
        for (name in listOf("accept", "ACCEPT")) {
            assertTrue(name, PageRequest.of(url, mapOf(name to "text/html"), isForMainFrame = false).isPage)
        }
        for (name in listOf("Range", "range", "RANGE")) {
            assertEquals("bytes=0-9", PageRequest.of(url, mapOf(name to "bytes=0-9"), isForMainFrame = false).range)
        }
    }

    @Test
    fun addressIsKeptAndRangeIsOptional() {
        val request = PageRequest.of(url, pageHeaders, isForMainFrame = false)
        assertEquals(url, request.url)
        assertNull(request.range)
    }
}
