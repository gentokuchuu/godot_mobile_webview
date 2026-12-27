package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Test

class PageScriptTest {
    @Test
    fun quotesAndBackslashesAreEscaped() = assertEquals(""""a\"b\\c'd"""", PageScript.quote("""a"b\c'd"""))

    @Test
    fun lineBreaksAreEscaped() =
        assertEquals(""""a\u000a\u000d\u2028\u2029b"""", PageScript.quote("a\n\r\u2028\u2029b"))

    @Test
    fun emojiIsEscaped() = assertEquals(""""\ud83d\ude00"""", PageScript.quote("😀"))

    @Test
    fun onlyLettersThatCouldBreakTheScriptAreEscaped() {
        val escaped = (0..0x1F) + listOf(0x2028, 0x2029) + (0xD800..0xDFFF)
        for (code in Char.MIN_VALUE.code..Char.MAX_VALUE.code) {
            val letter = code.toChar()
            val wanted = when {
                code in escaped -> "\\u" + code.toString(16).padStart(4, '0')
                letter == '"' || letter == '\\' -> "\\$letter"
                else -> "$letter"
            }
            assertEquals("\"$wanted\"", PageScript.quote("$letter"))
        }
    }

    @Test
    fun lettersWithAccentsAreKept() = assertEquals("\"Tiếng Việt\"", PageScript.quote("Tiếng Việt"))

    @Test
    fun scriptGoesRightAfterTheDoctype() {
        val script = PageScript.INSERTED
        assertEquals("<!DOCTYPE html>$script\n<html>", insert("<!DOCTYPE html>\n<html>"))
        assertEquals("\n<!-- a > b -->\n<!doctype html>$script<p>", insert("\n<!-- a > b -->\n<!doctype html><p>"))
        assertEquals("$script<p>no doctype <!DOCTYPE html>", insert("<p>no doctype <!DOCTYPE html>"))
        assertEquals("\uFEFF<!DOCTYPE html>$script<p>Việt", insert("\uFEFF<!DOCTYPE html><p>Việt"))
    }

    private fun insert(page: String) = String(PageScript.insertInto(page.toByteArray()))

    @Test
    fun messageArrivesAsAnEventOnTheDocument() = assertEquals(
        """document.dispatchEvent(new CustomEvent('message', { detail: "{\"type\":\"a\"}" }));""",
        PageScript.deliver("""{"type":"a"}"""),
    )
}
