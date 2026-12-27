package io.github.gentokuchuu.mobilewebview

object MimeType {
    const val PAGE = "text/html"
    private const val UNKNOWN = "application/octet-stream"
    private val BY_EXTENSION = mapOf(
        "html" to PAGE,
        "css" to "text/css",
        "js" to "text/javascript",
        "mjs" to "text/javascript",
        "json" to "application/json",
        "txt" to "text/plain",
        "svg" to "image/svg+xml",
        "png" to "image/png",
        "gif" to "image/gif",
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "webp" to "image/webp",
        "ico" to "image/x-icon",
        "mp3" to "audio/mpeg",
        "ogg" to "audio/ogg",
        "wav" to "audio/wav",
        "mp4" to "video/mp4",
        "webm" to "video/webm",
        "woff" to "font/woff",
        "woff2" to "font/woff2",
        "ttf" to "font/ttf",
        "otf" to "font/otf",
        "wasm" to "application/wasm",
    )

    fun of(path: String): String = BY_EXTENSION[path.substringAfterLast('.', "").lowercase()] ?: UNKNOWN

    fun encodingOf(mimeType: String): String? {
        val isText = mimeType.startsWith("text/") || mimeType == "application/json" || mimeType == "image/svg+xml"
        return if (isText) "utf-8" else null
    }
}
