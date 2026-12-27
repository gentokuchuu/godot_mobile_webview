package io.github.gentokuchuu.mobilewebview

interface PageListener {
    fun onMessage(page: PageView, text: String)
    fun onLoaded(page: PageView, url: String)
    fun onFailed(page: PageView, reason: String)
    fun onUnresponsive(page: PageView)
    fun onResponsive(page: PageView)
}
