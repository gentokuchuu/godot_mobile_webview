package io.github.gentokuchuu.mobilewebview

import org.junit.Assert.assertEquals
import org.junit.Test

class SingleAnswerTest {
    private val heard = mutableListOf<Boolean>()
    private val answer = SingleAnswer { heard.add(it) }

    @Test
    fun onlyTheFirstAnswerCounts() {
        answer.give(true)
        answer.give(false)
        assertEquals(listOf(true), heard)
    }

    @Test
    fun answerAfterTheQuestionIsTakenAwayIsIgnored() {
        answer.refuse()
        answer.give(true)
        assertEquals(emptyList<Boolean>(), heard)
    }
}
