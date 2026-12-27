package io.github.gentokuchuu.mobilewebview

class PageLoads(private val askIfComplete: ((Boolean) -> Unit) -> Unit, private val onLoaded: (String) -> Unit) {
    private var started = 0
    private var told = 0

    fun start() {
        started += 1
    }

    fun finish(url: String) {
        val load = started
        if (load == told) return
        askIfComplete { isComplete ->
            if (isComplete && load == started && load != told) {
                told = load
                onLoaded(url)
            }
        }
    }
}
