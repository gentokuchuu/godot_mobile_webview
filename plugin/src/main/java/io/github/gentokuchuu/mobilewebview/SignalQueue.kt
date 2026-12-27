package io.github.gentokuchuu.mobilewebview

import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger

class SignalQueue(private val runOnGameThread: (() -> Unit) -> Unit) {
    private class Signal(val page: Int, val emit: () -> Unit)

    private val latestPage = AtomicInteger()
    private val waiting = ConcurrentLinkedQueue<Signal>()
    private var isEmitting = false

    fun startPage(): Int = latestPage.incrementAndGet()

    fun send(page: Int, emit: () -> Unit) {
        waiting.add(Signal(page, emit))
        runOnGameThread { if (!isEmitting) emitOneByOne() }
    }

    private fun emitOneByOne() {
        val signal = nextOfLatestPage()
        isEmitting = signal != null
        if (signal == null) return
        signal.emit()
        runOnGameThread(::emitOneByOne)
    }

    private fun nextOfLatestPage(): Signal? {
        while (true) {
            val signal = waiting.poll() ?: return null
            if (signal.page == latestPage.get()) return signal
        }
    }
}
