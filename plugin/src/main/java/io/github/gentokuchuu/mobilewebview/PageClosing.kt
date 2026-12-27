package io.github.gentokuchuu.mobilewebview

class PageClosing(
    private val askPage: (() -> Unit) -> Unit,
    private val later: (() -> Unit) -> Unit,
    private val stopProcess: () -> Boolean,
    private val finish: () -> Unit,
) {
    private val answer = SingleAnswer { isAlive -> if (isAlive) finishOnce() else stopFirst() }
    private var isFinished = false

    fun start(isFrozen: Boolean) {
        if (isFrozen) {
            answer.give(false)
            return
        }
        askPage { answer.give(true) }
        later { answer.give(false) }
    }

    fun onProcessGone() {
        answer.refuse()
        finishOnce()
    }

    private fun stopFirst() {
        if (stopProcess()) later(::finishOnce) else finishOnce()
    }

    private fun finishOnce() {
        if (isFinished) return
        isFinished = true
        finish()
    }
}
