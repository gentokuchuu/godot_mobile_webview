package io.github.gentokuchuu.mobilewebview

class PageRequest(val url: String, val range: String? = null, val isPage: Boolean = false) {
    companion object {
        fun of(url: String, headers: Map<String, String>, isForMainFrame: Boolean): PageRequest {
            val acceptsPage = header(headers, "Accept")?.startsWith(MimeType.PAGE) == true
            return PageRequest(url, header(headers, "Range"), isForMainFrame || acceptsPage)
        }

        private fun header(headers: Map<String, String>, name: String): String? =
            headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value
    }
}
