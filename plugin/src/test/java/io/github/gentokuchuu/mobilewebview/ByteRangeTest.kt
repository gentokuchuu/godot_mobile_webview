package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ByteRangeTest {
    @Test
    fun fromAPlaceToTheEnd() = assertEquals(ByteRange(10, 99, 100), ByteRange.parse("bytes=10-", 100))

    @Test
    fun betweenTwoPlaces() = assertEquals(ByteRange(10, 19, 100), ByteRange.parse("bytes=10-19", 100))

    @Test
    fun lastBytes() = assertEquals(ByteRange(95, 99, 100), ByteRange.parse("bytes=-5", 100))

    @Test
    fun endIsCutToTheFile() = assertEquals(ByteRange(10, 99, 100), ByteRange.parse("bytes=10-500", 100))

    @Test
    fun rangesThatMakeNoSenseAreIgnored() {
        assertNull(ByteRange.parse("bytes=100-", 100))
        assertNull(ByteRange.parse("bytes=20-10", 100))
        assertNull(ByteRange.parse("bytes=-", 100))
        assertNull(ByteRange.parse("bytes=-0", 100))
        assertNull(ByteRange.parse("bytes=0-1,5-6", 100))
        assertNull(ByteRange.parse("lines=0-1", 100))
        assertNull(ByteRange.parse("bytes=0-", 0))
    }

    @Test
    fun headerNamesTheWholeSize() = assertEquals("bytes 10-19/100", ByteRange(10, 19, 100).contentRange)
}
