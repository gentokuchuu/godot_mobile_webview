package io.github.gentokuchuu.mobilewebview

import java.io.InputStream

class PageAnswer(
    val status: Int,
    val reason: String,
    val mimeType: String,
    val headers: Map<String, String>,
    val body: InputStream,
) {
    val encoding: String? get() = MimeType.encodingOf(mimeType)
}
