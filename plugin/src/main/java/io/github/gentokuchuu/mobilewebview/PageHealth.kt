package io.github.gentokuchuu.mobilewebview

import android.os.Build
import android.webkit.WebView
import android.webkit.WebViewRenderProcess
import android.webkit.WebViewRenderProcessClient
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.Q)
class PageHealth(
    private val onUnresponsive: () -> Unit,
    private val onResponsive: () -> Unit,
) : WebViewRenderProcessClient() {
    override fun onRenderProcessUnresponsive(view: WebView, renderer: WebViewRenderProcess?) = onUnresponsive()

    override fun onRenderProcessResponsive(view: WebView, renderer: WebViewRenderProcess?) = onResponsive()
}
