package io.github.gentokuchuu.mobilewebview

import java.io.InputStream

class PageServer(private val address: PageAddress, private val files: PageFiles) {
    fun answer(request: PageRequest): PageAnswer? {
        if (request.isPage && address.isOtherSite(request.url)) return empty(403, "Forbidden")
        if (!address.isInsideGame(request.url)) return null
        val path = address.filePathOf(request.url) ?: return missing()
        val file = files.open(path) ?: return missing()
        if (request.isPage && MimeType.of(path) == MimeType.PAGE) return whole(path, withScript(file))
        val total = file.available().toLong()
        val range = request.range?.let { ByteRange.parse(it, total) }
        return if (range == null) whole(path, file) else part(path, file, range)
    }

    private fun withScript(file: InputStream): InputStream =
        PageScript.insertInto(file.use { it.readBytes() }).inputStream()

    private fun whole(path: String, file: InputStream): PageAnswer =
        PageAnswer(200, "OK", MimeType.of(path), COMMON_HEADERS, file)

    private fun part(path: String, file: InputStream, range: ByteRange): PageAnswer =
        PageAnswer(
            206,
            "Partial Content",
            MimeType.of(path),
            COMMON_HEADERS + ("Content-Range" to range.contentRange),
            FilePart(file, range),
        )

    private fun missing(): PageAnswer = empty(404, "Not Found")

    private fun empty(status: Int, reason: String): PageAnswer =
        PageAnswer(status, reason, "text/plain", emptyMap(), ByteArray(0).inputStream())

    private companion object {
        val COMMON_HEADERS = mapOf("Accept-Ranges" to "bytes", "Cache-Control" to "no-cache")
    }
}
