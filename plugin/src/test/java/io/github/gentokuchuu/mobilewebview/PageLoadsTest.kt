package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Test

class PageLoadsTest {
    private val heard = mutableListOf<String>()
    private val answers = ArrayDeque<(Boolean) -> Unit>()
    private val loads = PageLoads({ answers.addLast(it) }, { heard.add(it) })

    @Test
    fun loadedPageIsTold() {
        loads.start()
        finish("page", isComplete = true)
        assertEquals(listOf("page"), heard)
    }

    @Test
    fun movingInsideTheLoadedPageIsNotTold() {
        loads.start()
        finish("page", isComplete = true)
        finish("page#log", isComplete = true)
        assertEquals(listOf("page"), heard)
    }

    @Test
    fun movingInsideThePageBeforeItIsLoadedIsNotTold() {
        loads.start()
        finish("page#early", isComplete = false)
        assertEquals(emptyList<String>(), heard)
        finish("page#early", isComplete = true)
        assertEquals(listOf("page#early"), heard)
    }

    @Test
    fun twoQuestionsAboutOneLoadTellItOnce() {
        loads.start()
        loads.finish("page#early")
        loads.finish("page#early")
        while (answers.isNotEmpty()) answers.removeFirst()(true)
        assertEquals(listOf("page#early"), heard)
    }

    @Test
    fun everyNewLoadIsTold() {
        repeat(2) {
            loads.start()
            finish("page", isComplete = true)
        }
        assertEquals(listOf("page", "page"), heard)
    }

    @Test
    fun lateAnswerOfThePageBeforeIsIgnored() {
        loads.start()
        loads.finish("first")
        loads.start()
        answers.removeFirst()(true)
        assertEquals(emptyList<String>(), heard)
        finish("second", isComplete = true)
        assertEquals(listOf("second"), heard)
    }

    private fun finish(url: String, isComplete: Boolean) {
        loads.finish(url)
        if (answers.isNotEmpty()) answers.removeFirst()(isComplete)
    }
}
