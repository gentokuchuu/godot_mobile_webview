package io.github.gentokuchuu.mobilewebview

class SingleAnswer(private val onAnswer: (Boolean) -> Unit) {
    private var isOver = false

    fun give(isYes: Boolean) {
        if (isOver) return
        isOver = true
        onAnswer(isYes)
    }

    fun refuse() {
        isOver = true
    }
}
