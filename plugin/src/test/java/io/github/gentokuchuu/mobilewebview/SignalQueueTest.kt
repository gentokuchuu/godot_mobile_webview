package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Test

class SignalQueueTest {
    private val gameThread = ArrayDeque<() -> Unit>()
    private val heard = mutableListOf<String>()
    private val queue = SignalQueue { gameThread.addLast(it) }

    @Test
    fun signalsArriveInOrder() {
        val page = queue.startPage()
        listOf("one", "two", "three").forEach { send(page, it) }
        runGameThread()
        assertEquals(listOf("one", "two", "three"), heard)
    }

    @Test
    fun signalsOfThePageBeforeAreDropped() {
        val old = queue.startPage()
        send(old, "old")
        val new = queue.startPage()
        send(old, "old again")
        send(new, "new")
        runGameThread()
        assertEquals(listOf("new"), heard)
    }

    @Test
    fun gameThatOpensAnotherPageWhileHearingASignalHearsNoMoreOfTheOldOne() {
        val old = queue.startPage()
        send(old, "result") { queue.startPage() }
        send(old, "close")
        runGameThread()
        assertEquals(listOf("result"), heard)
    }

    private fun send(page: Int, text: String, reaction: () -> Unit = {}) = queue.send(page) {
        gameThread.addLast {
            heard.add(text)
            reaction()
        }
    }

    private fun runGameThread() {
        while (gameThread.isNotEmpty()) gameThread.removeFirst()()
    }
}
