package io.github.gentokuchuu.mobilewebview

import android.util.AndroidRuntimeException
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot

class MobileWebViewPlugin(godot: Godot) : GodotPlugin(godot), PageListener {
    private val turns: PageTurns<PageView> = PageTurns(::closePage, ::takeBackButton) { backButton.give() }
    private val page: PageView? get() = turns.page
    private var question: PlayerQuestion? = null
    private var isAway = false
    private val signals = SignalQueue { runOnRenderThread(it) }
    private val backButton = BackButton(::tellBackPressed)

    override fun getPluginName() = "MobileWebView"

    override fun getPluginSignals() =
        setOf(MESSAGE, LOADED, FAILED, UNRESPONSIVE, RESPONSIVE, BACK_PRESSED, ANSWERED)

    @UsedByGodot
    fun open(gameUrl: String) {
        val number = signals.startPage()
        runOnHostThread { turns.open(number) { createPage(gameUrl, number) } }
    }

    @UsedByGodot
    fun postMessage(message: String) = runOnHostThread { page?.send(message) }

    @UsedByGodot
    fun eval(code: String) = runOnHostThread { page?.run(code) }

    @UsedByGodot
    fun ask(text: String, yes: String, no: String) = runOnHostThread { askPlayer(PlayerQuestion.Words(text, yes, no)) }

    @UsedByGodot
    fun stopAsking() = runOnHostThread { closeQuestion() }

    @UsedByGodot
    fun close() {
        signals.startPage()
        runOnHostThread { turns.close() }
    }

    override fun onMainPause() {
        isAway = true
        page?.pause()
    }

    override fun onMainResume() {
        isAway = false
        page?.resume()
    }

    override fun onMainDestroy() = turns.close()

    override fun onMessage(page: PageView, text: String) = emit(page, MESSAGE, text)

    override fun onLoaded(page: PageView, url: String) = emit(page, LOADED, url)

    override fun onFailed(page: PageView, reason: String) {
        if (page !== this.page) return
        turns.close()
        tellFailure(page.number, reason)
    }

    override fun onUnresponsive(page: PageView) = emit(page, UNRESPONSIVE)

    override fun onResponsive(page: PageView) = emit(page, RESPONSIVE)

    private fun emit(page: PageView, signal: SignalInfo, vararg values: Any) {
        if (page === this.page) signals.send(page.number) { emitSignal(signal, *values) }
    }

    private fun askPlayer(words: PlayerQuestion.Words) {
        val activity = activity ?: return
        val page = page ?: return
        if (question?.words == words) return
        closeQuestion()
        question = PlayerQuestion(activity, words) { isYes ->
            question = null
            emit(page, ANSWERED, isYes)
        }
    }

    private fun closeQuestion() {
        question?.close()
        question = null
    }

    private fun createPage(gameUrl: String, number: Int): PageView? {
        val address = PageAddress.of(gameUrl)
        val activity = activity
        if (address == null || activity == null) {
            tellFailure(number, "Only pages inside the game can be opened, not $gameUrl")
            return null
        }
        return try {
            PageView(activity, address, number, this).also { if (isAway) it.pause() }
        } catch (error: AndroidRuntimeException) {
            tellMissingWebView(number, error)
        } catch (error: UnsupportedOperationException) {
            tellMissingWebView(number, error)
        }
    }

    private fun tellMissingWebView(number: Int, error: Exception): PageView? {
        tellFailure(number, "This device has no working WebView: ${error.message}")
        return null
    }

    private fun tellFailure(number: Int, reason: String) = signals.send(number) { emitSignal(FAILED, reason) }

    private fun closePage(closing: PageView, onClosed: () -> Unit) {
        closeQuestion()
        closing.close(onClosed)
        godot.renderView?.view?.requestFocus()
    }

    private fun takeBackButton() = backButton.take(activity, godot.renderView?.view)

    private fun tellBackPressed() {
        val number = page?.number ?: turns.waitingNumber ?: return
        signals.send(number) { emitSignal(BACK_PRESSED) }
    }

    private companion object {
        val MESSAGE = SignalInfo("ipc_message", String::class.java)
        val LOADED = SignalInfo("page_load_finished", String::class.java)
        val FAILED = SignalInfo("page_failed", String::class.java)
        val UNRESPONSIVE = SignalInfo("page_unresponsive")
        val RESPONSIVE = SignalInfo("page_responsive")
        val ANSWERED = SignalInfo("question_answered", Boolean::class.javaObjectType)
        val BACK_PRESSED = SignalInfo("back_pressed")
    }
}
