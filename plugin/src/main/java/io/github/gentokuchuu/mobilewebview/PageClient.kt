package io.github.gentokuchuu.mobilewebview

import android.graphics.Bitmap
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient

class PageClient(
    private val address: PageAddress,
    private val server: PageServer,
    private val loads: PageLoads,
    private val onFailed: (String) -> Unit,
    private val onProcessGone: () -> Unit,
) : WebViewClient() {
    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        val pageRequest = PageRequest.of(request.url.toString(), request.requestHeaders, request.isForMainFrame)
        val answer = server.answer(pageRequest) ?: return null
        return WebResourceResponse(
            answer.mimeType,
            answer.encoding,
            answer.status,
            answer.reason,
            answer.headers,
            answer.body,
        )
    }

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
        !address.mayOpen(request.url.toString(), request.isForMainFrame)

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) = loads.start()

    override fun onPageFinished(view: WebView, url: String) = loads.finish(url)

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (request.isForMainFrame) onFailed("The page could not be opened: ${error.description}")
    }

    override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
        if (request.isForMainFrame) onFailed("The page is not in the game: ${request.url.path}")
    }

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        onProcessGone()
        return true
    }
}
