package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MimeTypeTest {
    @Test
    fun extensionDecides() {
        assertEquals("text/javascript", MimeType.of("page/game.js"))
        assertEquals("audio/mpeg", MimeType.of("page/song.v2.MP3"))
    }

    @Test
    fun unknownFilesAreBytes() {
        assertEquals("application/octet-stream", MimeType.of("page/LICENSE"))
        assertEquals("application/octet-stream", MimeType.of("page/a.xyz"))
    }

    @Test
    fun onlyTextHasAnEncoding() {
        assertEquals("utf-8", MimeType.encodingOf("application/json"))
        assertNull(MimeType.encodingOf("image/png"))
    }
}
