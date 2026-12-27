package io.github.gentokuchuu.mobilewebview

import android.webkit.JavascriptInterface

class PageMessages(private val receive: (String) -> Unit) {
    @JavascriptInterface
    fun postMessage(text: String) = receive(text)

    companion object {
        const val NAME = "ipc"
    }
}
