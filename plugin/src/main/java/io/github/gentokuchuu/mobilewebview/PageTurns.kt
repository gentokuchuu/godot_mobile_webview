package io.github.gentokuchuu.mobilewebview

class PageTurns<Page : Any>(
    private val closePage: (Page, () -> Unit) -> Unit,
    private val takeBackButton: () -> Unit,
    private val giveBackButton: () -> Unit,
) {
    private class Waiting<Page>(val number: Int, val create: () -> Page?)

    @Volatile
    var page: Page? = null
        private set

    val waitingNumber: Int?
        get() = waiting?.number

    private var waiting: Waiting<Page>? = null
    private var isClosing = false

    fun open(number: Int, create: () -> Page?) {
        close()
        waiting = Waiting(number, create)
        if (!isClosing) openWaiting()
    }

    fun close() {
        waiting = null
        val closing = page ?: return
        page = null
        isClosing = true
        closePage(closing, ::onClosed)
    }

    private fun onClosed() {
        isClosing = false
        openWaiting()
    }

    private fun openWaiting() {
        val opening = waiting
        waiting = null
        page = opening?.create?.invoke()
        if (page == null) giveBackButton() else takeBackButton()
    }
}
