package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Test

class PageClosingTest {
    private val steps = mutableListOf<String>()
    private val waits = ArrayDeque<() -> Unit>()
    private var answer: () -> Unit = {}
    private var canStop = true
    private val closing = PageClosing(
        askPage = { answer = it },
        later = { waits.addLast(it) },
        stopProcess = {
            steps.add("stop")
            canStop
        },
        finish = { steps.add("finish") },
    )

    @Test
    fun pageThatAnswersIsClosedWithoutStoppingItsProcess() {
        closing.start(isFrozen = false)
        assertEquals(emptyList<String>(), steps)
        answer()
        passTime()
        assertEquals(listOf("finish"), steps)
    }

    @Test
    fun processOfAPageThatDoesNotAnswerIsStoppedFirst() {
        closing.start(isFrozen = false)
        waits.removeFirst()()
        assertEquals(listOf("stop"), steps)
        closing.onProcessGone()
        answer()
        passTime()
        assertEquals(listOf("stop", "finish"), steps)
    }

    @Test
    fun pageKnownToBeFrozenIsStoppedAtOnce() {
        closing.start(isFrozen = true)
        assertEquals(listOf("stop"), steps)
    }

    @Test
    fun phoneThatCannotStopTheProcessClosesThePageAnyway() {
        canStop = false
        closing.start(isFrozen = true)
        assertEquals(listOf("stop", "finish"), steps)
    }

    @Test
    fun missingNewsOfTheStoppedProcessDoesNotBlockTheNextPage() {
        closing.start(isFrozen = true)
        passTime()
        assertEquals(listOf("stop", "finish"), steps)
    }

    @Test
    fun processThatEndsByItselfWhileWaitingClosesThePage() {
        closing.start(isFrozen = false)
        closing.onProcessGone()
        passTime()
        assertEquals(listOf("finish"), steps)
    }

    private fun passTime() {
        while (waits.isNotEmpty()) waits.removeFirst()()
    }
}
