package io.github.gentokuchuu.mobilewebview

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import java.io.IOException

@SuppressLint("SetJavaScriptEnabled")
class PageView(activity: Activity, address: PageAddress, val number: Int, private val listener: PageListener) {
    private val webView = WebView(activity)
    private var isPaused = false
    private var isUnresponsive = false
    private var isProcessGone = false
    private var closing: PageClosing? = null
    private val mainThread = Handler(Looper.getMainLooper())

    init {
        val isDebuggable = activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        WebView.setWebContentsDebuggingEnabled(isDebuggable)
        val assets = activity.assets
        val server = PageServer(address) { path ->
            try {
                assets.open(path)
            } catch (_: IOException) {
                null
            }
        }
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            textZoom = NORMAL_TEXT_PERCENT
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(false)
        }
        webView.setBackgroundColor(Color.BLACK)
        webView.overScrollMode = View.OVER_SCROLL_NEVER
        webView.isLongClickable = false
        webView.isHapticFeedbackEnabled = false
        webView.setOnLongClickListener { true }
        webView.addJavascriptInterface(PageMessages { listener.onMessage(this, it) }, PageMessages.NAME)
        webView.webViewClient = PageClient(
            address,
            server,
            PageLoads(::askIfComplete) { listener.onLoaded(this, it) },
            { listener.onFailed(this, it) },
            ::onProcessGone,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            webView.webViewRenderProcessClient = PageHealth(
                {
                    isUnresponsive = true
                    listener.onUnresponsive(this)
                },
                {
                    isUnresponsive = false
                    listener.onResponsive(this)
                },
            )
        }
        activity.addContentView(webView, ViewGroup.LayoutParams(MATCH, MATCH))
        webView.requestFocus()
        webView.loadUrl(address.webUrl)
    }

    fun send(message: String) = run(PageScript.deliver(message))

    fun run(code: String) = webView.evaluateJavascript(code, null)

    fun pause() {
        isPaused = true
        webView.onPause()
        webView.pauseTimers()
    }

    fun resume() {
        isPaused = false
        webView.resumeTimers()
        webView.onResume()
    }

    private fun askIfComplete(onAnswer: (Boolean) -> Unit) =
        webView.evaluateJavascript(IS_COMPLETE) { onAnswer(it == "true") }

    fun close(onClosed: () -> Unit) {
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeJavascriptInterface(PageMessages.NAME)
        if (isPaused) webView.resumeTimers()
        val closing = PageClosing(
            { onAnswer -> webView.evaluateJavascript(SMALLEST_SCRIPT) { onAnswer() } },
            { action -> mainThread.postDelayed(action, LONGEST_ANSWER_MILLISECONDS) },
            ::stopProcess,
            { destroy(onClosed) },
        )
        this.closing = closing
        if (isProcessGone) closing.onProcessGone() else closing.start(isUnresponsive)
    }

    private fun stopProcess(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && webView.webViewRenderProcess?.terminate() == true

    private fun onProcessGone() {
        isProcessGone = true
        val closing = closing
        if (closing == null) listener.onFailed(this, "Android stopped the page.") else mainThread.post(closing::onProcessGone)
    }

    private fun destroy(onDestroyed: () -> Unit) {
        webView.destroy()
        mainThread.post(onDestroyed)
    }

    private companion object {
        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val NORMAL_TEXT_PERCENT = 100
        const val SMALLEST_SCRIPT = "0"
        const val IS_COMPLETE = "document.readyState === 'complete'"
        const val LONGEST_ANSWER_MILLISECONDS = 1000L
    }
}
