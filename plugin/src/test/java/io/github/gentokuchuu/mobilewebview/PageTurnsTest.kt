package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageTurnsTest {
    private var finishClosing: () -> Unit = {}
    private var hasBackButton = false
    private val turns = PageTurns<String>(
        closePage = { _, onClosed -> finishClosing = onClosed },
        takeBackButton = { hasBackButton = true },
        giveBackButton = { hasBackButton = false },
    )

    @Test
    fun firstPageOpensAtOnceAndTakesTheBackButton() {
        turns.open(1) { "first" }
        assertEquals("first", turns.page)
        assertTrue(hasBackButton)
    }

    @Test
    fun nextPageWaitsUntilTheOldOneIsClosed() {
        turns.open(1) { "first" }
        turns.open(2) { "second" }
        assertNull(turns.page)
        finishClosing()
        assertEquals("second", turns.page)
    }

    @Test
    fun backButtonIsKeptWhileAPageWaitsToOpen() {
        turns.open(1) { "first" }
        turns.open(2) { "second" }
        assertTrue(hasBackButton)
        assertEquals(2, turns.waitingNumber)
        finishClosing()
        assertTrue(hasBackButton)
        assertNull(turns.waitingNumber)
    }

    @Test
    fun backButtonIsKeptUntilTheLastPageIsClosed() {
        turns.open(1) { "first" }
        turns.close()
        assertTrue(hasBackButton)
        assertNull(turns.waitingNumber)
        finishClosing()
        assertFalse(hasBackButton)
    }

    @Test
    fun onlyTheLatestWaitingPageOpens() {
        turns.open(1) { "first" }
        turns.open(2) { "second" }
        turns.open(3) { "third" }
        finishClosing()
        assertEquals("third", turns.page)
    }

    @Test
    fun closingAlsoCancelsTheWaitingPage() {
        turns.open(1) { "first" }
        turns.open(2) { "second" }
        turns.close()
        finishClosing()
        assertNull(turns.page)
        assertFalse(hasBackButton)
    }

    @Test
    fun pageThatCannotOpenGivesTheBackButtonBack() {
        turns.open(1) { "first" }
        turns.open(2) { null }
        finishClosing()
        assertNull(turns.page)
        assertFalse(hasBackButton)
    }
}
