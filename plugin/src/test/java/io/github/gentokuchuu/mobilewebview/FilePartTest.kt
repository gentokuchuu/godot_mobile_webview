package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class FilePartTest {
    private val whole = ByteArray(100) { (it + 100).toByte() }
    private val wanted = whole.copyOfRange(40, 60)
    private val part = FilePart(whole.inputStream(), ByteRange(40, 59, 100))

    @Test
    fun readerThatSkipsToThePlaceItselfGetsThePart() {
        assertEquals(60, part.available())
        assertEquals(40, part.skip(40))
        assertArrayEquals(wanted, part.readBytes())
    }

    @Test
    fun readerThatDoesNotSkipGetsTheSamePart() = assertArrayEquals(wanted, part.readBytes())

    @Test
    fun readingByteByByte() {
        assertEquals(140, part.read())
        repeat(19) { part.read() }
        assertEquals(-1, part.read())
        assertEquals(0, part.available())
    }

    @Test
    fun skippingStopsAtTheEndOfThePart() {
        assertEquals(60, part.skip(500))
        assertEquals(-1, part.read())
    }
}
